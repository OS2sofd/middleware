package dk.digitalidentity.brugertjek.integration.nemlogin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;

import dk.digitalidentity.brugertjek.config.BrugertjekConfiguration;
import dk.digitalidentity.brugertjek.dao.municipality.Municipality;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.AssignedRole;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.Authenticator;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.AuthenticatorsResponse;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.Employee;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.EmployeeSearchRequest;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.EmployeeSearchResponse;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.Scope;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// lookups in the NemLog-in IdM API (MitID Erhverv)
@Slf4j
@Service
@RequiredArgsConstructor
public class NemLoginService {
	private final NemLoginRestClientFactory restClientFactory;
	private final NemLoginTokenCache tokenCache;
	private final BrugertjekConfiguration configuration;

	private final ExecutorService executor = Executors.newFixedThreadPool(8);

	@PreDestroy
	public void shutdown() {
		executor.shutdownNow();
	}

	// all MitID Erhverv accounts with the person's CPR, including their credentials and roles
	public List<MitIDErhvervAccount> findAccounts(Municipality municipality, MitIDErhvervSearch search) {
		List<Employee> matches = findEmployees(municipality, search);

		// look up credentials and roles for all matching accounts in parallel
		List<CompletableFuture<MitIDErhvervAccount>> futures = matches.stream()
			.map(employee -> {
				CompletableFuture<List<Authenticator>> credentials = CompletableFuture.supplyAsync(() -> getAuthenticators(municipality, employee.getUuid()), executor);
				CompletableFuture<List<AssignedRole>> roles = CompletableFuture.supplyAsync(() -> getRoles(municipality, employee.getUuid()), executor);

				return credentials.thenCombine(roles, (c, r) -> toAccount(employee, c, r));
			})
			.toList();

		return futures.stream().map(CompletableFuture::join).toList();
	}

	// fake accounts for brugertjek.devmode.mitIdErhvervDevMode, covering the states the UI can show
	public List<MitIDErhvervAccount> dummyAccounts(Municipality municipality, String userId) {
		Authenticator local = new Authenticator();
		local.setType("LocalIdentityProvider");
		local.setStatus("Active");
		local.setId(userId + "@kommune.dk");

		Authenticator privateMitId = new Authenticator();
		privateMitId.setType("PrivateMitId");
		privateMitId.setStatus("Active");

		Scope scope = new Scope();
		scope.setType("Cvr");
		scope.setValue(municipality.getCvr());

		AssignedRole adminRole = new AssignedRole();
		adminRole.setName("Brugeradministrator");
		adminRole.setDescription("Administrator der kan oprette og administrere brugere");
		adminRole.setScope(scope);
		adminRole.setFrom("2025-01-01");

		AssignedRole signingRole = new AssignedRole();
		signingRole.setName("Signering");
		signingRole.setScope(scope);
		signingRole.setFrom("2025-03-15");
		signingRole.setTo("2027-03-15");

		// active account with credentials and roles
		MitIDErhvervAccount active = new MitIDErhvervAccount();
		active.setUuid("3f2504e0-4f89-11d3-9a0c-0305e82c3301");
		active.setRid("12345678");
		active.setStatus("Active");
		active.setName("Test " + userId);
		active.setEmail(userId + "@kommune.dk");
		active.setCredentials(new ArrayList<>(List.of(local, privateMitId)));
		active.setRoles(new ArrayList<>(List.of(adminRole, signingRole)));

		// suspended account without credentials, where the roles lookup "failed"
		MitIDErhvervAccount suspended = new MitIDErhvervAccount();
		suspended.setUuid("9a1c3b7e-2d4f-4e8a-b6c5-1f0e9d8c7b6a");
		suspended.setRid("87654321");
		suspended.setStatus("Suspended");
		suspended.setName("Test " + userId);
		suspended.setEmail(userId + ".old@kommune.dk");
		suspended.setCredentials(new ArrayList<>());
		suspended.setRoles(null);

		log.info(municipality.getName() + " (" + municipality.getCvr() + ") : DEVMODE: Returning dummy MitID Erhverv accounts for " + userId);

		return List.of(active, suspended);
	}

	// searches by CPR. If that finds nothing, or NemLog-in did not search on it, searches by email and keeps the accounts with the person's CPR.
	// searchString matches given name, surname and email - and CPR when it is 10 digits
	private List<Employee> findEmployees(Municipality municipality, MitIDErhvervSearch search) {
		String context = municipality.getName() + " (" + municipality.getCvr() + ") : MitID Erhverv search for " + search.userId();
		String cpr = normalizeCpr(search.cpr());

		boolean anySearchAccepted = false;

		List<Employee> result = search(municipality, context, "CPR", cpr);
		if (result != null) {
			anySearchAccepted = true;

			List<Employee> matches = result.stream().filter(e -> hasCpr(e, cpr)).toList();
			if (!matches.isEmpty()) {
				return matches;
			}

			if (result.isEmpty()) {
				log.info(context + " : no accounts found by CPR, falling back to search by email");
			}
			else {
				log.warn(context + " : search by CPR returned " + result.size() + " accounts, but none with the person's CPR - falling back to search by email");
			}
		}
		else {
			log.warn(context + " : search by CPR was rejected by NemLog-in, falling back to search by email");
		}

		List<Employee> matches = Collections.emptyList();

		if (StringUtils.hasText(search.email())) {
			result = search(municipality, context, "email", search.email());
			if (result != null) {
				anySearchAccepted = true;
				matches = result.stream().filter(e -> hasCpr(e, cpr)).toList();
			}
		}
		else {
			log.info(context + " : the person has no email address in OS2sofd, cannot search by email");
		}

		if (!anySearchAccepted) {
			throw new MitIDErhvervSearchUnsupportedException(context + " : NemLog-in rejected every search request (CPR, email)");
		}

		if (!matches.isEmpty()) {
			log.warn(context + " : found " + matches.size() + " accounts by email that the search by CPR did not find - check how NemLog-in searches on CPR");
		}

		return matches;
	}

	// returns null if NemLog-in rejects the search request
	private List<Employee> search(Municipality municipality, String context, String criteria, String searchString) {
		try {
			EmployeeSearchResponse response = withToken(municipality, token -> restClientFactory.getRestClient(municipality).post()
				.uri(configuration.getNemlogin().getBaseUrl() + "/api/administration/identity/employee/search")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.body(EmployeeSearchRequest.of(searchString))
				.retrieve()
				.body(EmployeeSearchResponse.class));

			if (response == null || response.getEmployees() == null) {
				return Collections.emptyList();
			}

			// more hits than maxCount - the person's account may be among those we did not get
			if (response.getTotalCount() > response.getCount()) {
				log.warn(context + " : search by " + criteria + " found " + response.getTotalCount() + " accounts, only " + response.getCount() + " were returned - accounts may be missing");
			}

			return response.getEmployees();
		}
		catch (HttpClientErrorException.BadRequest ex) {
			log.warn(context + " : search by " + criteria + " was rejected by NemLog-in: " + ex.getResponseBodyAsString(), ex);
			return null;
		}
	}

	private static boolean hasCpr(Employee employee, String cpr) {
		return employee.getProfile() != null && Objects.equals(normalizeCpr(employee.getProfile().getCprNumber()), cpr);
	}

	// returns null if the lookup failed, so the UI can tell "none" apart from "unknown"
	private List<Authenticator> getAuthenticators(Municipality municipality, String employeeUuid) {
		try {
			AuthenticatorsResponse response = withToken(municipality, token -> restClientFactory.getRestClient(municipality).get()
				.uri(configuration.getNemlogin().getBaseUrl() + "/api/administration/identity/employee/" + employeeUuid + "/authenticators")
				.header("Authorization", "Bearer " + token)
				.retrieve()
				.body(AuthenticatorsResponse.class));

			return (response != null && response.getAuthenticators() != null) ? response.getAuthenticators() : new ArrayList<>();
		}
		catch (Exception ex) {
			log.warn(municipality.getName() + " (" + municipality.getCvr() + ") : Unable to fetch MitID Erhverv credentials for " + employeeUuid, ex);
			return null;
		}
	}

	// returns null if the lookup failed, so the UI can tell "none" apart from "unknown"
	private List<AssignedRole> getRoles(Municipality municipality, String employeeUuid) {
		try {
			AssignedRole[] response = withToken(municipality, token -> restClientFactory.getRestClient(municipality).get()
				.uri(configuration.getNemlogin().getBaseUrl() + "/api/administration/rights/identity/" + employeeUuid + "/roles")
				.header("Authorization", "Bearer " + token)
				.retrieve()
				.body(AssignedRole[].class));

			return (response != null) ? Arrays.asList(response) : new ArrayList<>();
		}
		catch (Exception ex) {
			log.warn(municipality.getName() + " (" + municipality.getCvr() + ") : Unable to fetch MitID Erhverv roles for " + employeeUuid, ex);
			return null;
		}
	}

	private interface TokenCall<T> {
		T call(String token);
	}

	// performs the call with a cached token, and retries once with a fresh token if NemLog-in rejects it
	private <T> T withToken(Municipality municipality, TokenCall<T> call) {
		try {
			return call.call(tokenCache.getToken(municipality));
		}
		catch (HttpClientErrorException.Unauthorized ex) {
			tokenCache.invalidate(municipality);

			return call.call(tokenCache.getToken(municipality));
		}
	}

	private static MitIDErhvervAccount toAccount(Employee employee, List<Authenticator> credentials, List<AssignedRole> roles) {
		MitIDErhvervAccount account = new MitIDErhvervAccount();
		account.setUuid(employee.getUuid());
		account.setRid(employee.getRid());
		account.setStatus(employee.getStatus());
		account.setEmail(employee.getEmailAddress());
		account.setCredentials(credentials);
		account.setRoles(roles);

		if (employee.getProfile() != null) {
			account.setName(joinName(employee.getProfile().getGivenName(), employee.getProfile().getSurname()));
		}

		return account;
	}

	private static String joinName(String givenName, String surname) {
		return ((givenName != null ? givenName : "") + " " + (surname != null ? surname : "")).trim();
	}

	private static String normalizeCpr(String cpr) {
		return (cpr != null) ? cpr.replace("-", "").trim() : null;
	}
}

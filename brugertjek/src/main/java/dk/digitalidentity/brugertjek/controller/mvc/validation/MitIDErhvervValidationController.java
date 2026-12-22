package dk.digitalidentity.brugertjek.controller.mvc.validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.HttpClientErrorException;

import dk.digitalidentity.brugertjek.config.BrugertjekConfiguration;
import dk.digitalidentity.brugertjek.dao.municipality.Municipality;
import dk.digitalidentity.brugertjek.dao.municipality.MunicipalityService;
import dk.digitalidentity.brugertjek.integration.Validation;
import dk.digitalidentity.brugertjek.integration.nemlogin.MitIDErhvervAccount;
import dk.digitalidentity.brugertjek.integration.nemlogin.MitIDErhvervSearch;
import dk.digitalidentity.brugertjek.integration.nemlogin.MitIDErhvervSearchUnsupportedException;
import dk.digitalidentity.brugertjek.integration.nemlogin.NemLoginKeystoreException;
import dk.digitalidentity.brugertjek.integration.nemlogin.NemLoginService;
import dk.digitalidentity.brugertjek.security.RequireAnyRole;
import dk.digitalidentity.brugertjek.security.SecurityUtil;
import dk.digitalidentity.brugertjek.util.Constants;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequireAnyRole
public class MitIDErhvervValidationController {
	private static final String LABEL = "MitID Erhverv";

	private final NemLoginService nemLoginService;
	private final MunicipalityService municipalityService;
	private final SecurityUtil securityUtil;
	private final BrugertjekConfiguration configuration;

	// called after the OS2sofd lookup, which puts the person's CPR on the session
	@GetMapping("/validate/mitiderhverv")
	public String validateMitIDErhverv(Model model, HttpSession session) {
		String userId = (String) session.getAttribute(Constants.USER_ID);
		String cpr = (String) session.getAttribute(Constants.CPR);
		Municipality municipality = municipalityService.findByCvr(securityUtil.getCvr());

		List<MitIDErhvervAccount> accounts = Collections.emptyList();
		List<Validation> validations = new ArrayList<>();

		// dev mode returns fake accounts without calling NemLog-in, and does not need a CPR from OS2sofd
		if (municipality != null && configuration.getDevMode().isMitIdErhvervDevMode()) {
			accounts = nemLoginService.dummyAccounts(municipality, userId);
			validations.addAll(validate(userId, accounts));
		}
		else if (municipality == null || !municipality.isNemloginEnabled()) {
			validations.add(new Validation(LABEL, Constants.STATUS_WARNING, "Opslag i MitID Erhverv er ikke sat op"));
		}
		else if (cpr == null) {
			validations.add(new Validation(LABEL, Constants.STATUS_WARNING, "Kan ikke slå op i MitID Erhverv, da personens CPR ikke blev fundet i OS2sofd"));
		}
		else {
			try {
				MitIDErhvervSearch search = new MitIDErhvervSearch(userId, cpr,
						(String) session.getAttribute(Constants.EMAIL));

				accounts = nemLoginService.findAccounts(municipality, search);

				log.info("MitID Erhverv lookup for " + userId + " in " + municipality.getName() + " (" + municipality.getCvr() + "): found " + accounts.size() + " account(s)");

				validations.addAll(validate(userId, accounts));
			}
			catch (NemLoginKeystoreException ex) {
				log.error("MitID Erhverv lookup for " + userId + " failed, the NemLog-in keystore for " + municipality.getName() + " (" + municipality.getCvr() + ") could not be loaded", ex);
				validations.add(new Validation(LABEL, Constants.STATUS_ERROR, "Fejl i opsætningen af NemLog-in nøglelageret"));
			}
			catch (MitIDErhvervSearchUnsupportedException ex) {
				log.error("MitID Erhverv lookup for " + userId + " in " + municipality.getName() + " (" + municipality.getCvr() + ") failed, NemLog-in rejected every search request - the search request format needs fixing", ex);
				validations.add(new Validation(LABEL, Constants.STATUS_ERROR, "Søgning i MitID Erhverv er ikke mulig"));
			}
			catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden ex) {
				// the token is already refreshed once on 401, so this means the certificate is not registered in NemLog-in or lacks the needed rights
				log.error("MitID Erhverv lookup for " + userId + " was rejected by NemLog-in (HTTP " + ex.getStatusCode().value() + "), check that the certificate for " + municipality.getName() + " (" + municipality.getCvr() + ") is registered with the right privileges", ex);
				validations.add(new Validation(LABEL, Constants.STATUS_ERROR, "Fejl i opsætningen af NemLog-in - adgang blev afvist"));
			}
			catch (Exception ex) {
				log.warn("MitID Erhverv lookup for " + userId + " in " + municipality.getName() + " (" + municipality.getCvr() + ") failed", ex);
				validations.add(new Validation(LABEL, Constants.STATUS_ERROR, "Ingen forbindelse!"));
			}
		}

		model.addAttribute("validations", validations);
		model.addAttribute("accounts", accounts);

		return "user/result-mitiderhverv :: result";
	}

	private static List<Validation> validate(String userId, List<MitIDErhvervAccount> accounts) {
		List<Validation> validations = new ArrayList<>();

		if (accounts.isEmpty()) {
			validations.add(new Validation(LABEL, Constants.STATUS_WARNING, userId + " har ingen MitID Erhverv konto"));
			return validations;
		}

		for (MitIDErhvervAccount account : accounts) {
			if (!account.isActive()) {
				validations.add(new Validation(LABEL, Constants.STATUS_WARNING, "Kontoen " + account.getRid() + " har status " + account.getStatusText()));
			}
		}

		if (validations.isEmpty()) {
			validations.add(new Validation(LABEL, Constants.STATUS_SUCCESS, userId + " har " + accounts.size() + (accounts.size() == 1 ? " aktiv konto" : " aktive konti")));
		}

		return validations;
	}
}

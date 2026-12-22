package dk.digitalidentity.brugertjek.integration.nemlogin;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import dk.digitalidentity.brugertjek.config.BrugertjekConfiguration;
import dk.digitalidentity.brugertjek.dao.municipality.Municipality;
import dk.digitalidentity.brugertjek.integration.nemlogin.model.TokenResponse;
import lombok.RequiredArgsConstructor;

// access tokens for the NemLog-in IdM API, one per municipality (CVR)
@Component
@RequiredArgsConstructor
public class NemLoginTokenCache {
	// the keystore settings are kept so a token issued for an old certificate is not reused after the keystore is changed
	private record CachedToken(String token, LocalDateTime expires, String keystorePath, String keystorePassword) { }

	private final Map<String, CachedToken> tokens = new ConcurrentHashMap<>();
	private final NemLoginRestClientFactory restClientFactory;
	private final BrugertjekConfiguration configuration;

	public String getToken(Municipality municipality) {
		CachedToken cached = tokens.get(municipality.getCvr());
		if (cached != null && cached.expires().isAfter(LocalDateTime.now())
				&& Objects.equals(cached.keystorePath(), municipality.getNemloginKeystorePath())
				&& Objects.equals(cached.keystorePassword(), municipality.getNemloginKeystorePassword())) {
			return cached.token();
		}

		TokenResponse response = restClientFactory.getRestClient(municipality).post()
			.uri(configuration.getNemlogin().getBaseUrl() + "/api/administration/idmlogin/tls/authenticate")
			.contentType(MediaType.APPLICATION_JSON)
			.body("{}")
			.retrieve()
			.body(TokenResponse.class);

		if (response == null || response.getAccessToken() == null) {
			throw new IllegalStateException("NemLog-in returned no access token for " + municipality.getName() + " (" + municipality.getCvr() + ")");
		}

		// refresh at half the lifetime, so a token never expires in the middle of a lookup
		tokens.put(municipality.getCvr(), new CachedToken(response.getAccessToken(), LocalDateTime.now().plusSeconds(response.getExpiresIn() / 2), municipality.getNemloginKeystorePath(), municipality.getNemloginKeystorePassword()));

		return response.getAccessToken();
	}

	public void invalidate(Municipality municipality) {
		tokens.remove(municipality.getCvr());
	}
}

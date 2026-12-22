package dk.digitalidentity.brugertjek.integration.nemlogin;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.ClientTlsStrategyBuilder;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.util.Timeout;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;
import org.springframework.web.client.RestClient;

import dk.digitalidentity.brugertjek.dao.municipality.Municipality;
import lombok.extern.slf4j.Slf4j;

// one mTLS RestClient per municipality, using the municipality's own NemLog-in keystore
@Slf4j
@Component
public class NemLoginRestClientFactory {
	private record CachedClient(String keystorePath, String keystorePassword, CloseableHttpClient httpClient, RestClient restClient) { }

	private final Map<String, CachedClient> clients = new ConcurrentHashMap<>();

	public RestClient getRestClient(Municipality municipality) {
		CachedClient cached = clients.get(municipality.getCvr());

		// rebuild if the keystore settings were changed in the database
		if (cached == null || !Objects.equals(cached.keystorePath(), municipality.getNemloginKeystorePath()) || !Objects.equals(cached.keystorePassword(), municipality.getNemloginKeystorePassword())) {
			CachedClient previous = cached;

			CloseableHttpClient httpClient = buildHttpClient(municipality);
			cached = new CachedClient(municipality.getNemloginKeystorePath(), municipality.getNemloginKeystorePassword(), httpClient, buildRestClient(httpClient));
			clients.put(municipality.getCvr(), cached);

			// release the connection pool of the client we just replaced
			if (previous != null) {
				close(municipality, previous.httpClient());
			}
		}

		return cached.restClient();
	}

	private static CloseableHttpClient buildHttpClient(Municipality municipality) {
		SSLContext sslContext;
		try {
			char[] password = municipality.getNemloginKeystorePassword().toCharArray();

			// server certificates are validated against the default JVM truststore
			sslContext = SSLContextBuilder.create()
				.loadKeyMaterial(ResourceUtils.getFile(municipality.getNemloginKeystorePath()), password, password)
				.build();
		}
		catch (Exception ex) {
			throw new NemLoginKeystoreException("Unable to load NemLog-in keystore " + municipality.getNemloginKeystorePath() + " for " + municipality.getName() + " (" + municipality.getCvr() + ")", ex);
		}

		// the employee search returns the whole organisation and can be slow, so allow a long response time
		RequestConfig requestConfig = RequestConfig.custom()
			.setConnectionRequestTimeout(Timeout.ofSeconds(30))
			.setResponseTimeout(Timeout.ofSeconds(180))
			.build();

		return HttpClients.custom()
			.setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
				.setTlsSocketStrategy(ClientTlsStrategyBuilder.create().setSslContext(sslContext).buildClassic())
				.build())
			.setDefaultRequestConfig(requestConfig)
			.build();
	}

	private static RestClient buildRestClient(CloseableHttpClient httpClient) {
		return RestClient.builder()
			.requestFactory(new HttpComponentsClientHttpRequestFactory(httpClient))
			.defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
			.build();
	}

	private static void close(Municipality municipality, CloseableHttpClient httpClient) {
		try {
			httpClient.close();
		}
		catch (IOException ex) {
			log.warn("Unable to close replaced NemLog-in HTTP client for " + municipality.getName() + " (" + municipality.getCvr() + ")", ex);
		}
	}
}

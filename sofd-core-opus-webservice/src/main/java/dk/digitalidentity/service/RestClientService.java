package dk.digitalidentity.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.apache.hc.client5.http.ssl.DefaultClientTlsStrategy;
import org.apache.hc.client5.http.ssl.TlsSocketStrategy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import dk.digitalidentity.config.OpusConfiguration;
import dk.digitalidentity.dao.municipality.Municipality;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

@Service
@RequiredArgsConstructor
public class RestClientService {
	private final OpusConfiguration opusConfiguration;

	private Map<String, RestClient> opusRestClientMap = new HashMap<>();
	private Map<String, RestClient> sofdRestClientMap = new HashMap<>();

	@SneakyThrows
	public RestClient getSofdRestClient(Municipality municipality) {
		RestClient restClient = sofdRestClientMap.get(municipality.getCvr());
		if (restClient != null) {
			return restClient;
		}

		CloseableHttpClient httpClient = HttpClients.custom()
		    .build();

	    HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);

        restClient = RestClient.builder()
            .baseUrl(municipality.getSofdUrl())
            .requestFactory(requestFactory)
            .defaultHeader("Content-Type", "application/json")
            .defaultHeader("Accept", "application/json")
            .defaultHeader("ApiKey", municipality.getSofdApiKey())
            .defaultHeader("ClientVersion", "1.0.0")

            .build();

        sofdRestClientMap.put(municipality.getCvr(), restClient);
	    
	    return restClient;
	}
	
	@SneakyThrows
	public RestClient getOpusRestClient(Municipality municipality) {
		RestClient restClient = opusRestClientMap.get(municipality.getCvr());
		if (restClient != null) {
			return restClient;
		}

	    SSLContext sslContext = SSLContextBuilder
	    	.create()
	        .loadKeyMaterial(
	            new FileSystemResource(municipality.getKeystorePath()).getFile(),
	            municipality.getKeystorePassword().toCharArray(),
	            municipality.getKeystorePassword().toCharArray()
	        )
	        .build();
	    
	    TlsSocketStrategy tlsSocketStrategy = new DefaultClientTlsStrategy(sslContext);
	    
	    HttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder
            .create()
            .setTlsSocketStrategy(tlsSocketStrategy)
            .build();
	    
	    CloseableHttpClient httpClient = HttpClients.custom()
	        .setConnectionManager(connectionManager)
	        .build();

	    HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);

        Jaxb2RootElementHttpMessageConverter xmlConverter = new Jaxb2RootElementHttpMessageConverter();
        xmlConverter.setSupportedMediaTypes(List.of(
            MediaType.TEXT_XML,
            MediaType.APPLICATION_XML,
            new MediaType("application", "soap+xml")
        ));

        restClient = RestClient.builder()
            .baseUrl(opusConfiguration.getOpusUrl())
            .requestFactory(requestFactory)
            .configureMessageConverters(builder -> {
                builder.addCustomConverter(xmlConverter);
                builder.registerDefaults();
            })
            .defaultHeader("Content-Type", "text/xml; charset=utf-8")
            .defaultHeader("Accept", "text/xml, application/xml")
            .build();
	    
        opusRestClientMap.put(municipality.getCvr(), restClient);
	    
	    return restClient;
	}
}

package dk.digitalidentity.cics.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.cookie.StandardCookieSpec;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.DefaultClientTlsStrategy;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import javax.net.ssl.SSLContext;
import java.security.GeneralSecurityException;

@Slf4j
@Configuration
public class RestClientConfiguration {

    /**
     * Trusts self-signed server certificates. Only meant for local development against
     * services running with a self-signed certificate, never enable it in production.
     */
    @Value("${cics.ssl.trust-self-signed:false}")
    private boolean trustSelfSigned;

    @Bean
    public RestClient restClient() throws GeneralSecurityException {
        HttpClientBuilder httpClientBuilder = HttpClients.custom()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setCookieSpec(StandardCookieSpec.STRICT)
                        .build());

        if (trustSelfSigned) {
            log.warn("cics.ssl.trust-self-signed is enabled: self-signed certificates are trusted. Do not use this in production!");

            SSLContext sslContext = SSLContextBuilder.create()
                    // a self-signed certificate is a chain of exactly one certificate
                    .loadTrustMaterial(null, (chain, authType) -> chain.length == 1)
                    .build();

            httpClientBuilder.setConnectionManager(PoolingHttpClientConnectionManagerBuilder.create()
                    .setTlsSocketStrategy(new DefaultClientTlsStrategy(sslContext))
                    .build());
        }

        CloseableHttpClient httpClient = httpClientBuilder.build();

        return RestClient.builder()
                .requestFactory(new BufferingClientHttpRequestFactory(
                        new HttpComponentsClientHttpRequestFactory(httpClient)))
                .build();
    }
}

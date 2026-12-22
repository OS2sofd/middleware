package dk.digitalidentity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "opus")
public class OpusConfiguration {
	private String opusUrl = "https://opus.integration.kmd.dk/lpe/employee-info";
}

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
	public String opusUrl = "https://opus-api-prod.prod01.apimanagement.eu10.hana.ondemand.com/lpe/employee-info";
}

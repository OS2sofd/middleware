package dk.digitalidentity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "nexus")
public class NexusSyncConfiguration {
	private boolean emailEnabled = false;
	private String emailFrom = "no-reply@digital-identity.dk";
	private String emailFromName = "SOFD Nexus Sync";
	private String emailHost;
	private String emailPort = "465";
	private String emailProtocol = "smtps";
	private String emailUsername;
	private String emailPassword;
	private boolean emailAuth = true;
	private boolean emailStartTlsEnabled = true;
	private boolean emailStartTlsRequired = true;
	private String syncApiKey;
}
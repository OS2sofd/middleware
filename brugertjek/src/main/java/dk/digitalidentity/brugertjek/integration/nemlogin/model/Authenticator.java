package dk.digitalidentity.brugertjek.integration.nemlogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import dk.digitalidentity.brugertjek.integration.nemlogin.MitIDErhvervLabels;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Authenticator {
	// NemLog-in returns more fields, these are the ones we show
	private String uuid;
	private String type;
	private String status;
	private String id;

	public String getTypeText() {
		return MitIDErhvervLabels.credentialType(type);
	}

	public String getStatusText() {
		return MitIDErhvervLabels.status(status);
	}
}

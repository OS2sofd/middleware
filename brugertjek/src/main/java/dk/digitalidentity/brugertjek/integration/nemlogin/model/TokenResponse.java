package dk.digitalidentity.brugertjek.integration.nemlogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenResponse {
	private String accessToken;
	private String tokenType;
	private int expiresIn;
}

package dk.digitalidentity.brugertjek.integration.nemlogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeProfile {
	private String givenName;
	private String surname;
	private String cprNumber;
}

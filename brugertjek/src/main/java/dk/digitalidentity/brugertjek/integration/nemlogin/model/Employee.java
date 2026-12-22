package dk.digitalidentity.brugertjek.integration.nemlogin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Employee {
	private long id;
	private String uuid;
	private String rid;
	private String status;
	private String emailAddress;
	private EmployeeProfile profile;
}

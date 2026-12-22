package dk.digitalidentity.integration.sofd.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Manager {
	private String managerUuid;
	private String orgunitUuid;

	// only sent when SOFD has a payroll organisation, where SOFD picks the manager of an orgunit among the managers
	// of the payroll orgunits that are mapped to it
	private String employeeId;
}

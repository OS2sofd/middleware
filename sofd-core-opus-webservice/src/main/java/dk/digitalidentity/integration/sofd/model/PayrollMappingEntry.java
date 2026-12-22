package dk.digitalidentity.integration.sofd.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * One orgunit in the payroll organisation in SOFD, and the orgunit that its employments are placed in. masterId is
 * the LOS id. orgUnitUuid is null when SOFD has no orgunit to place the employments in.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PayrollMappingEntry {
	private String masterId;
	private String payrollOrgUnitUuid;
	private String orgUnitUuid;
}

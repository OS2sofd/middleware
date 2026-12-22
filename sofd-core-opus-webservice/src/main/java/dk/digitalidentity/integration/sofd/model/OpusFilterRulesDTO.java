package dk.digitalidentity.integration.sofd.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

// SOFD adds fields to this over time, and the ones this integration does not use must not make the run fail
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpusFilterRulesDTO {
	private boolean enabled;
	private List<String> positionIds;
	private List<String> positionNames;
	private List<String> losIds;
	private String orgUnitInfix;
	private List<String> invalidPositionNames;

	// true when SOFD keeps the orgunits from OPUS in a payroll organisation of their own, and decides which orgunit
	// an employment is placed in. Not sent by SOFD versions without that feature
	private boolean payrollOrganisation;
}

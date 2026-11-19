package dk.digitalidentity.integration.sofd.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Manager {
	private String managerUuid;
	private String orgunitUuid;
}

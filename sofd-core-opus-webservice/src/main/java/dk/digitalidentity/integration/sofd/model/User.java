package dk.digitalidentity.integration.sofd.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {
	private String master;
	private String masterId;
	private String uuid;
	private String userId;
	private String employeeId;
	private String userType;

	// we are not master of the disabled-state, so we read it from OS2sofd (we need it to determine if a person is
	// active), but we never send it back - otherwise we would overwrite changes performed by e.g. the AD integration
	// in the timespan between us reading the person and us patching the person.
	// note that WRITE_ONLY is seen from the perspective of this object - Jackson will write the value INTO this
	// field when parsing a response from OS2sofd, but it will not be included when we serialize a request
	@JsonProperty(access = Access.WRITE_ONLY)
	private Boolean disabled;
}

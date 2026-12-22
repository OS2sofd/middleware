package dk.digitalidentity.brugertjek.integration.nemlogin.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import lombok.Setter;

// body (EmployeeSearchFilter) for POST /api/administration/identity/employee/search
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmployeeSearchRequest {

	// matches given name, surname and email address - and CPR when it is 10 digits
	private String searchString;

	// required by the API. Limits the result, so a broad search never returns the whole organisation
	private int maxCount = 100;

	// required by the API, but obsolete and unused
	private boolean removeUuidFromResultSet = false;

	public static EmployeeSearchRequest of(String searchString) {
		EmployeeSearchRequest request = new EmployeeSearchRequest();
		request.setSearchString(searchString);

		return request;
	}
}

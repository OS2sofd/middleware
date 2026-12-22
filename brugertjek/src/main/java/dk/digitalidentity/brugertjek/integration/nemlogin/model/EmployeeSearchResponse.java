package dk.digitalidentity.brugertjek.integration.nemlogin.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeSearchResponse {
	private List<Employee> employees;

	// number of hits in total, and how many of them were returned (limited by maxCount)
	private int totalCount;
	private int count;
}

package dk.digitalidentity.integration.sofd.model;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import dk.digitalidentity.dao.employment.Employment;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Affiliation {
    private String uuid;
    private String master;
    private String masterId;
    private String startDate;
    private String stopDate;
    private boolean deleted;
    private String orgUnitUuid;
    private String employeeId;
    private String employmentTerms;
    private String employmentTermsText;
    private String payGrade;
    private String payGradeText;
    private String wageStep;
    private Double workingHoursDenominator;
    private Double workingHoursNumerator;
    private String positionId;
    private String positionName;
    private String affiliationType;
    private String superiorLevel;
    private String subordinateLevel;
    
    // used only internally - we flag it to identify all managers that we should send to OS2sofd in the manager-update-step
	@JsonIgnore
	private transient boolean manager;

	public static Affiliation fromEmployment(Employment employment, String master, String orgUnitUuid) {
		Affiliation affiliation = new Affiliation();
		affiliation.setMaster(master);
		affiliation.setMasterId(employment.getEmployeeId());
		affiliation.setStartDate(employment.getStartDate().toString());

		if (employment.getStopDate() == null || Objects.equals("9999-12-31", employment.getStopDate().toString())) {
			affiliation.setStopDate(null);
		}
		else if (employment.getStopDate() != null) {
			affiliation.setStopDate(employment.getStopDate().toString());
		}

		affiliation.setOrgUnitUuid(orgUnitUuid);
		affiliation.setEmployeeId(employment.getEmployeeId());
		affiliation.setEmploymentTerms(employment.getEmploymentTerms());
		affiliation.setEmploymentTermsText(employment.getEmploymentTermsText());
		affiliation.setPayGrade(employment.getPayGrade());
//		affiliation.setPayGradeText(employment.getPayGradeText());
//		affiliation.setWageStep(employment.getWageStep());
		affiliation.setWorkingHoursDenominator(employment.getWorkingHoursDenominator());
		affiliation.setWorkingHoursNumerator(employment.getWorkingHoursNumerator());
		affiliation.setPositionId(employment.getPositionId());
		affiliation.setPositionName(employment.getPositionName());
		affiliation.setAffiliationType("EMPLOYEE");
//		affiliation.setSuperiorLevel(employment.getSuperiorLevel());
//		affiliation.setSubordinateLevel(employment.getSubordinateLevel());
		
		affiliation.setManager(employment.isManager());
		
		return affiliation;
	}
}

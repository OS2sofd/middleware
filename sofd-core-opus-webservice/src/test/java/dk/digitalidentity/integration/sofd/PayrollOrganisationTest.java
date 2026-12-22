package dk.digitalidentity.integration.sofd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dk.digitalidentity.dao.employment.Employment;
import dk.digitalidentity.dao.municipality.Municipality;
import dk.digitalidentity.integration.sofd.model.Affiliation;
import dk.digitalidentity.integration.sofd.model.Manager;
import dk.digitalidentity.integration.sofd.model.OpusFilterRulesDTO;
import dk.digitalidentity.integration.sofd.model.OrgUnit;
import dk.digitalidentity.integration.sofd.model.PayrollMappingEntry;
import dk.digitalidentity.integration.sofd.model.Person;

/**
 * When SOFD keeps the orgunits from OPUS in a payroll organisation, SOFD decides which orgunit an employment is
 * placed in. Without that (an older SOFD, or the feature turned off) everything works the way it always has.
 */
public class PayrollOrganisationTest {
	private SofdCoreService service;
	private Municipality municipality;

	@BeforeEach
	public void setup() {
		service = new SofdCoreService();
		municipality = new Municipality();
	}

	@Test
	public void theSettingsOfASofdWithoutTheFeatureMeanThatThereIsNoPayrollOrganisation() throws Exception {
		OpusFilterRulesDTO rules = SofdCoreService.jsonMapper.readValue("{\"enabled\":true,\"positionIds\":[],\"positionNames\":[],\"losIds\":[],\"orgUnitInfix\":\"\"}", OpusFilterRulesDTO.class);

		assertFalse(rules.isPayrollOrganisation());
		assertTrue(rules.isEnabled());
	}

	// SOFD already sends takeoverMasters, which this integration has no use for
	@Test
	public void fieldsThisIntegrationDoesNotKnowAreIgnored() throws Exception {
		OpusFilterRulesDTO rules = SofdCoreService.jsonMapper.readValue("{\"enabled\":false,\"takeoverMasters\":[\"OPUS\"],\"payrollOrganisation\":true,\"somethingNew\":1}", OpusFilterRulesDTO.class);

		assertTrue(rules.isPayrollOrganisation());
	}

	@Test
	public void withoutAPayrollOrganisationTheOrgUnitIsTheLosUnitItself() {
		Map<String, OrgUnit> orgUnits = service.buildOrgUnitMap(municipality, List.of(orgUnit("los-100", "OPUS", "100"), orgUnit("other", "SOFD", "x")), null);

		assertEquals("los-100", orgUnits.get("100").getUuid());
		assertEquals(1, orgUnits.size());
	}

	@Test
	public void withAPayrollOrganisationTheOrgUnitIsTheOneSofdHasMappedTheLosIdTo() {
		// the payroll orgunit is among the orgunits as well, and must not be the one that is picked
		Map<String, OrgUnit> orgUnits = service.buildOrgUnitMap(municipality, List.of(orgUnit("payroll-100", "OPUS", "100"), orgUnit("payroll-200", "OPUS", "200")), mapping(entry("100", "payroll-100", "adm"), entry("200", "payroll-200", null)));

		assertEquals("adm", orgUnits.get("100").getUuid());
		assertNull(orgUnits.get("200"));
	}

	@Test
	public void anExistingEmploymentSofdHasNoOrgUnitForStaysWhereItIs() {
		Person person = person(affiliation("1", "old-orgunit"));

		OrgUnit orgUnit = service.orgUnitFor(new HashMap<>(), employment("1", "999"), person, true);

		assertEquals("old-orgunit", orgUnit.getUuid());
	}

	@Test
	public void aNewEmploymentSofdHasNoOrgUnitForIsLeftOut() {
		Person person = person(affiliation("1", "old-orgunit"));

		assertNull(service.orgUnitFor(new HashMap<>(), employment("2", "999"), person, true));
	}

	@Test
	public void withoutAPayrollOrganisationAnEmploymentWithoutAnOrgUnitIsSkippedAsBefore() {
		Person person = person(affiliation("1", "old-orgunit"));

		assertNull(service.orgUnitFor(new HashMap<>(), employment("1", "999"), person, false));
	}

	@Test
	public void theEmployeeIdOfAManagerIsOnlySentWhenItIsSet() throws Exception {
		Manager manager = new Manager();
		manager.setManagerUuid("m");
		manager.setOrgunitUuid("o");

		assertFalse(SofdCoreService.jsonMapper.writeValueAsString(manager).contains("employeeId"));

		manager.setEmployeeId("42");
		assertTrue(SofdCoreService.jsonMapper.writeValueAsString(manager).contains("\"employeeId\":\"42\""));
	}

	private static Person person(Affiliation... affiliations) {
		Person person = new Person();
		person.setAffiliations(new HashSet<>(List.of(affiliations)));

		return person;
	}

	private static Affiliation affiliation(String masterId, String orgUnitUuid) {
		Affiliation affiliation = new Affiliation();
		affiliation.setMaster("OPUS");
		affiliation.setMasterId(masterId);
		affiliation.setOrgUnitUuid(orgUnitUuid);

		return affiliation;
	}

	private static Employment employment(String employeeId, String losId) {
		Employment employment = new Employment();
		employment.setEmployeeId(employeeId);
		employment.setLosId(losId);

		return employment;
	}

	private static OrgUnit orgUnit(String uuid, String master, String masterId) {
		OrgUnit orgUnit = new OrgUnit();
		orgUnit.setUuid(uuid);
		orgUnit.setMaster(master);
		orgUnit.setMasterId(masterId);
		orgUnit.setTags(new HashSet<>());

		return orgUnit;
	}

	private static PayrollMappingEntry entry(String masterId, String payrollOrgUnitUuid, String orgUnitUuid) {
		PayrollMappingEntry entry = new PayrollMappingEntry();
		entry.setMasterId(masterId);
		entry.setPayrollOrgUnitUuid(payrollOrgUnitUuid);
		entry.setOrgUnitUuid(orgUnitUuid);

		return entry;
	}

	private static Map<String, PayrollMappingEntry> mapping(PayrollMappingEntry... entries) {
		Map<String, PayrollMappingEntry> result = new HashMap<>();
		for (PayrollMappingEntry entry : entries) {
			result.put(entry.getMasterId(), entry);
		}

		return result;
	}
}

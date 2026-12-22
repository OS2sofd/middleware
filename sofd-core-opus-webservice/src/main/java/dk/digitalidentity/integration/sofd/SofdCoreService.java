package dk.digitalidentity.integration.sofd;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

import dk.digitalidentity.dao.employment.Employment;
import dk.digitalidentity.dao.municipality.Municipality;
import dk.digitalidentity.integration.sofd.model.Affiliation;
import dk.digitalidentity.integration.sofd.model.Manager;
import dk.digitalidentity.integration.sofd.model.PayrollMappingEntry;
import dk.digitalidentity.integration.sofd.model.OpusFilterRulesDTO;
import dk.digitalidentity.integration.sofd.model.OrgUnit;
import dk.digitalidentity.integration.sofd.model.OrgUnitTag;
import dk.digitalidentity.integration.sofd.model.OrgUnitsDto2;
import dk.digitalidentity.integration.sofd.model.Person;
import dk.digitalidentity.integration.sofd.model.PersonsDto2;
import dk.digitalidentity.integration.sofd.model.User;
import dk.digitalidentity.service.RestClientService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SofdCoreService {
	private static final String SOFD_MASTER = "SOFD";
	private static final String SOFD_OU_TAG_NAME = "OPUS";
	private static final String OPUS_MASTER = "OPUS";
	private static final String OPUS_USERTYPE = "OPUS";
	private static final String INACTIVE_PERSON_PATCH_ERROR = "Attempting to patch an inactive person";
	private static final String INACTIVE_PERSON_CREATE_ERROR = "Attempting to create an inactive person";
	static final JsonMapper jsonMapper = JsonMapper.builder().disable(SerializationFeature.FAIL_ON_EMPTY_BEANS).build();
	private int errorCount = 0;

	@Value("${sofd.core.pagesize:1000}")
	private int pageSize;

	@Autowired
	private RestClientService restClientService;

	// TODO :refactor below for code-reuse, so we just call named methods for each update flow
	//  the code for delta/full is very similar :)
	@SneakyThrows
	public void deltaSync(Municipality municipality, List<Employment> employments) {
		// the "too many errors in a row" check is per municipality, so errors from the previous municipality
		// (or the previous run) should not count towards aborting this one
		errorCount = 0;

		OpusFilterRulesDTO rules = filterEmployments(employments, municipality);
		
		if (employments.size() == 0) {
			return;
		}

		List<OrgUnit> orgUnits = this.getOrgUnits(municipality);
		Map<String, PayrollMappingEntry> payrollMapping = rules.isPayrollOrganisation() ? getPayrollMapping(municipality) : null;
		Map<String, OrgUnit> orgUnitMap = buildOrgUnitMap(municipality, orgUnits, payrollMapping);
		
		log.info(municipality.getName() + " : Found " + orgUnits.size() + " orgunits");
		
		// TODO: perhaps only read relevant persons instead of ALL persons
		List<Person> persons = this.getPersons(municipality);
		Map<String, Person> personMap = persons.stream().collect(Collectors.toMap(Person::getCpr, Function.identity()));
		Map<String, PersonState> personStates = getPersonStates(persons);
		log.info(municipality.getName() + " : Found " + persons.size() + " persons");

		Map<String, List<Employment>> employmentMap = employments.stream().collect(Collectors.groupingBy(Employment::getCpr));
		log.info(municipality.getName() + " : " + employments.size() + " OPUS employments grouped on " + employmentMap.size() + " persons");
		
		List<Person> toBeUpdated = new ArrayList<>();
		List<Person> toBeCreated = new ArrayList<>();
		
		// update / create
		for (String cpr : employmentMap.keySet()) {
			List<Employment> employmentsForCpr = employmentMap.get(cpr);
			
			boolean changes = false;
			boolean create = false;
			Person person = personMap.get(cpr);
			if (person == null) {
				person = new Person();
				person.setMaster(OPUS_MASTER);
				person.setUsers(new HashSet<>());
				person.setAffiliations(new HashSet<>());
				person.setCpr(cpr);
				
				changes = true;
				create = true;
			}

			person.setFirstname(employmentsForCpr.getFirst().getFirstname());
			person.setSurname(employmentsForCpr.getFirst().getSurname());

			// add/update affiliations
			List<User> opusUsers = new ArrayList<>();
			for (Employment employment : employmentsForCpr) {
				OrgUnit orgUnit = orgUnitFor(orgUnitMap, employment, person, payrollMapping != null);
				if (orgUnit == null) {
					log.warn(municipality.getName() + " : could not find OU with LosID " + employment.getLosId() + " for employee " + employment.getEmployeeId());
					continue;
				}

				if (employment.getUserId() != null) {
					User user = new User();
					user.setMaster(OPUS_MASTER);
					user.setMasterId(employment.getUserId());
					user.setUserId(employment.getUserId());
					user.setEmployeeId(employment.getEmployeeId());
					user.setUserType(OPUS_USERTYPE);
					user.setUuid(UUID.randomUUID().toString());

					opusUsers.add(user);
				}
				
				Affiliation affiliation = person.getAffiliations()
					.stream()
					.filter(a -> Objects.equals(a.getMaster(), OPUS_MASTER) && Objects.equals(a.getMasterId(), employment.getEmployeeId()))
					.findFirst()
					.orElse(null);

				if (affiliation == null) {
					affiliation = Affiliation.fromEmployment(employment, OPUS_MASTER, orgUnit.getUuid());
					person.getAffiliations().add(affiliation);
					changes = true;
				}
				else {
					changes |= updateAffiliationFromEmployment(municipality, affiliation, employment, orgUnit);
				}
			}

			// add users
			for (User opusUser : opusUsers) {
				User user = person.getUsers().stream()
					.filter(u -> Objects.equals(OPUS_USERTYPE, u.getUserType()) && Objects.equals(OPUS_MASTER, u.getMaster()) && Objects.equals(opusUser.getUserId(), u.getUserId()))
					.findFirst()
					.orElse(null);
				
				if (user == null) {
					person.getUsers().add(opusUser);
					changes = true;
				}
				else {
					// should never happen, but let us support it
					if (!Objects.equals(user.getEmployeeId(), opusUser.getEmployeeId())) {
						user.setEmployeeId(opusUser.getEmployeeId());
						
						log.debug(municipality.getName() + " : updating employeeId on opus account " + opusUser.getUserId() + " to " + opusUser.getEmployeeId());

						changes = true;
					}
				}
			}
			
			if (changes && create && person.getAffiliations().size() == 0) {
				log.info(municipality.getName() + " : skipping create for employee " + (person.getFirstname() + " " + person.getSurname()) + " due to no active/valid affiliations");
				continue;
			}

			if (changes) {
				if (person.getUuid() == null) {
					toBeCreated.add(person);
				}
				else {
					toBeUpdated.add(person);
				}
			}
		}
		
		if (toBeCreated.size() > 0) {
			log.info(municipality.getName() + " : creating " + toBeCreated.size() + " persons");
			
			for (Person person : toBeCreated) {
				create(person, municipality);
			}
		}
		
		if (toBeUpdated.size() > 0) {
			log.info(municipality.getName() + " : updating " + toBeUpdated.size() + " persons");
			
			for (Person person : toBeUpdated) {
				update(person, municipality, personStates.get(person.getUuid()));
			}
		}
	}

	@SneakyThrows
	public void fullSync(Municipality municipality, List<Employment> employments) {
		// the "too many errors in a row" check is per municipality, so errors from the previous municipality
		// (or the previous run) should not count towards aborting this one
		errorCount = 0;

		if (employments.size() < 500) {
			log.error(municipality.getName() + " : aborting run - there are only " + employments.size() + " employments");
			return;
		}

		OpusFilterRulesDTO rules = filterEmployments(employments, municipality);

		List<OrgUnit> orgUnits = this.getOrgUnits(municipality);
		Map<String, PayrollMappingEntry> payrollMapping = rules.isPayrollOrganisation() ? getPayrollMapping(municipality) : null;
		Map<String, OrgUnit> orgUnitMap = buildOrgUnitMap(municipality, orgUnits, payrollMapping);
		
		log.info(municipality.getName() + " : Found " + orgUnits.size() + " orgunits");
		
		List<Person> persons = this.getPersons(municipality);
		Map<String, Person> personMap = persons.stream().collect(Collectors.toMap(Person::getCpr, Function.identity()));
		Map<String, PersonState> personStates = getPersonStates(persons);
		log.info(municipality.getName() + " : Found " + persons.size() + " persons");

		Map<String, List<Employment>> employmentMap = employments.stream().collect(Collectors.groupingBy(Employment::getCpr));
		log.info(municipality.getName() + " : " + employments.size() + " OPUS employments grouped on " + employmentMap.size() + " persons");
		
		List<Person> toBeUpdated = new ArrayList<>();
		List<Person> toBeCreated = new ArrayList<>();
		
		// update / create
		LocalDate today = LocalDate.now();
		for (String cpr : employmentMap.keySet()) {
			List<Employment> employmentsForCpr = employmentMap.get(cpr);
			
			boolean changes = false;
			boolean create = false;
			Person person = personMap.get(cpr);
			if (person == null) {
				person = new Person();
				person.setMaster(OPUS_MASTER);
				person.setUsers(new HashSet<>());
				person.setAffiliations(new HashSet<>());
				person.setCpr(cpr);
				
				changes = true;
				create = true;
			}

			person.setFirstname(employmentsForCpr.getFirst().getFirstname());
			person.setSurname(employmentsForCpr.getFirst().getSurname());

			// add/update affiliations
			List<User> opusUsers = new ArrayList<>();
			for (Employment employment : employmentsForCpr) {
				OrgUnit orgUnit = orgUnitFor(orgUnitMap, employment, person, payrollMapping != null);
				if (orgUnit == null) {
					log.warn(municipality.getName() + " : could not find OU with LosID " + employment.getLosId() + " for employee " + employment.getEmployeeId());
					continue;
				}

				if (employment.getUserId() != null) {
					User user = new User();
					user.setMaster(OPUS_MASTER);
					user.setMasterId(employment.getUserId());
					user.setUserId(employment.getUserId());
					user.setEmployeeId(employment.getEmployeeId());
					user.setUserType(OPUS_USERTYPE);
					user.setUuid(UUID.randomUUID().toString());

					opusUsers.add(user);
				}
				
				Affiliation affiliation = person.getAffiliations()
					.stream()
					.filter(a -> Objects.equals(a.getMaster(), OPUS_MASTER) && Objects.equals(a.getMasterId(), employment.getEmployeeId()))
					.findFirst()
					.orElse(null);

				if (affiliation == null) {
					affiliation = Affiliation.fromEmployment(employment, OPUS_MASTER, orgUnit.getUuid());
					person.getAffiliations().add(affiliation);
					changes = true;
				}
				else {
					changes |= updateAffiliationFromEmployment(municipality, affiliation, employment, orgUnit);
				}
			}
			
			// remove affiliations
			Iterator<Affiliation> affiliationsIterator = person.getAffiliations().iterator();
			while (affiliationsIterator.hasNext()) {
				Affiliation affiliation = affiliationsIterator.next();
				
				if (!Objects.equals(affiliation.getMaster(), OPUS_MASTER)) {
					continue;
				}
				
				// skip affiliations that are already stopped with a stop-date today or earlier
				if (affiliation.getStopDate() != null && affiliation.getStopDate().length() >= 10 && LocalDate.parse(affiliation.getStopDate().substring(0, 10)).isBefore(today)) {
					continue;
				}

				if (!employments.stream().anyMatch(e -> Objects.equals(e.getEmployeeId(), affiliation.getMasterId()))) {
					if (affiliation.getStartDate() != null && affiliation.getStartDate().length() >= 10 && LocalDate.parse(affiliation.getStartDate().substring(0,  10)).isAfter(today)) {
						affiliationsIterator.remove();
						log.info(municipality.getName() + " : removing non-started affiliation on employeeId " + affiliation.getEmployeeId());
					}
					else {
						affiliation.setStopDate(today.toString());
						log.debug(municipality.getName() + " : ending affiliation on employeeId " + affiliation.getEmployeeId());
					}

					changes = true;
				}
			}
			
			// add users
			for (User opusUser : opusUsers) {
				User user = person.getUsers().stream()
					.filter(u -> Objects.equals(OPUS_USERTYPE, u.getUserType()) && Objects.equals(OPUS_MASTER, u.getMaster()) && Objects.equals(opusUser.getUserId(), u.getUserId()))
					.findFirst()
					.orElse(null);
				
				if (user == null) {
					person.getUsers().add(opusUser);
					changes = true;
				}
				else {
					// should never happen, but let us support it
					if (!Objects.equals(user.getEmployeeId(), opusUser.getEmployeeId())) {
						user.setEmployeeId(opusUser.getEmployeeId());
						
						log.debug(municipality.getName() + " : updating employeeId on opus account " + opusUser.getUserId() + " to " + opusUser.getEmployeeId());

						changes = true;
					}
				}
			}
			
			// remove users
			Iterator<User> userIterator = person.getUsers().iterator();
			while (userIterator.hasNext()) {
				User user = userIterator.next();

				if (!Objects.equals(OPUS_USERTYPE, user.getUserType()) || !Objects.equals(OPUS_MASTER, user.getMaster())) {
					continue;
				}
				
				if (!opusUsers.stream().anyMatch(u -> Objects.equals(u.getUserId(), user.getUserId()))) {
					userIterator.remove();
					changes = true;
				}
			}
			
			if (changes && create && person.getAffiliations().size() == 0) {
				log.info(municipality.getName() + " : skipping create for employee " + (person.getFirstname() + " " + person.getSurname()) + " due to no active/valid affiliations");
				continue;
			}

			if (changes) {
				if (person.getUuid() == null) {
					toBeCreated.add(person);
				}
				else {
					toBeUpdated.add(person);
				}
			}
		}

		// identify active affiliations in OS2sofd that no longer exists in OPUS
		for (Person person : persons) {
			List<Employment> employmentsForCpr = employmentMap.get(person.getCpr());
			boolean changes = false;

			if (person.getAffiliations() != null) {
				for (Iterator<Affiliation> iterator = person.getAffiliations().iterator(); iterator.hasNext();) {
					Affiliation affiliation = iterator.next();
					
					// we only want to find open, unknown, OPUS affiliations
					if (!Objects.equals(affiliation.getMaster(), OPUS_MASTER)) {
						continue;
					}
					
					// skip affiliations that are already stopped
					if (affiliation.getStopDate() != null && affiliation.getStopDate().length() >= 10 && LocalDate.parse(affiliation.getStopDate().substring(0, 10)).isBefore(today)) {
						continue;
					}
					
					// if we have this affiliation, all is well
					if (employmentsForCpr != null && employmentsForCpr.stream().anyMatch(e -> Objects.equals(e.getEmployeeId(), affiliation.getEmployeeId()))) {
						continue;
					}
					
					// affiliation exists in OS2sofd, and we should remove it if the affiliation is planned for the future
					if (affiliation.getStartDate() != null && affiliation.getStartDate().length() >= 10) {
						LocalDate startDate = LocalDate.parse(affiliation.getStartDate().substring(0, 10));
						if (startDate.isAfter(today)) {
							changes = true;
							
							log.warn(municipality.getName() + " open/active affiliation in OS2sofd with employeeId " + affiliation.getEmployeeId() + " does not exist as active in OPUS anymore, and it planned for future in OS2sofd, so will delete in OS2sofd");
							
							iterator.remove();
							continue;
						}
					}

					// affiliation exists in OS2sofd, is still open, but no longer exists in data we get from OPUS, so close with stop-date today
					if (affiliation.getStopDate() == null) {
						affiliation.setStopDate(today.toString());
						changes = true;

						log.warn(municipality.getName() + " open/active affilation (with no stop-date) in OS2sofd with employeeId " + affiliation.getEmployeeId() + " does not exist as active in OPUS anymore, so will set stopDate to today in OS2sofd");
					}
					else if (affiliation.getStopDate().length() >= 10) {
						LocalDate stopDate = LocalDate.parse(affiliation.getStopDate().substring(0, 10));
						if (stopDate.isAfter(today)) {
							affiliation.setStopDate(today.toString());
							changes = true;

							log.warn(municipality.getName() + " open/active affilation (with future stop-date) in OS2sofd with employeeId " + affiliation.getEmployeeId() + " does not exist as active in OPUS anymore, so will set stopDate to today in OS2sofd");
						}
					}
				}
			}
			
			if (changes) {
				toBeUpdated.add(person);
			}
		}
		
		// finally remove OPUS account on any person that no longer has an active (or future) affiliation from OPUS
		LocalDate yesterday = today.minusDays(1);
		for (Person person : persons) {
			if (person.getUsers() == null) {
				continue;
			}

			for (Iterator<User> iterator = person.getUsers().iterator(); iterator.hasNext();) {
				User user = iterator.next();
				
				if (!Objects.equals(user.getUserType(), OPUS_USERTYPE)) {
					continue;
				}

				if (person.getAffiliations() == null || person.getAffiliations().stream()
						.filter(a -> Objects.equals(OPUS_MASTER, a.getMaster()))
						.filter(a -> Objects.equals(a.getMasterId(), user.getEmployeeId()))
						.filter(a -> a.getStopDate() == null || LocalDate.parse(a.getStopDate()).isAfter(yesterday))
						.count() == 0) {

					log.info(municipality.getName() + " : removing " + user.getUserId() + " from " + person.getFirstname() + " " + person.getSurname() + " because affilation is no longer valid");

					iterator.remove();
					
					if (!toBeUpdated.contains(person)) {
						toBeUpdated.add(person);
					}
				}
			}
		}

		if (toBeCreated.size() > 0) {
			log.info(municipality.getName() + " : creating " + toBeCreated.size() + " persons");
			
			for (Person person : toBeCreated) {
				create(person, municipality);
			}
		}
		
		if (toBeUpdated.size() > 0) {
			log.info(municipality.getName() + " : updating " + toBeUpdated.size() + " persons");
			
			for (Person person : toBeUpdated) {
				update(person, municipality, personStates.get(person.getUuid()));
			}
		}

		Map<String, String> losIds = new HashMap<>();
		for (Employment employment : employments) {
			losIds.put(employment.getEmployeeId(), employment.getLosId());
		}

		List<Manager> managers = new ArrayList<>();
		for (Person person : persons) {
			// we need to check for person.getUuid() as we do not have a UUID on new persons, and thus cannot load their manager-state
			if (StringUtils.hasText(person.getUuid()) && person.getAffiliations() != null) {
				for (Affiliation affiliation : person.getAffiliations()) {
					// the manager flag is only set on affiliations from OPUS, and affiliations from other masters can lack a startDate
					if (!Objects.equals(affiliation.getMaster(), OPUS_MASTER) || affiliation.getStartDate() == null) {
						continue;
					}

					LocalDate startDate = LocalDate.parse(affiliation.getStartDate());
					if (startDate.isAfter(today)) {
						continue;
					}
					
					// skip stopped managers
					if (affiliation.getStopDate() != null) {
						LocalDate stopDate = LocalDate.parse(affiliation.getStopDate());
						if (stopDate.isBefore(today)) {
							continue;
						}
					}

					if (affiliation.isManager()) {
						Manager manager = new Manager();
						manager.setManagerUuid(person.getUuid());
						manager.setOrgunitUuid(affiliation.getOrgUnitUuid());

						if (payrollMapping != null) {
							// the manager is sent for the payroll orgunit, and SOFD places it on the orgunit that one is mapped to
							PayrollMappingEntry entry = payrollMapping.get(losIds.get(affiliation.getMasterId()));
							if (entry == null) {
								continue;
							}

							manager.setOrgunitUuid(entry.getPayrollOrgUnitUuid());
							manager.setEmployeeId(affiliation.getMasterId());
						}
						
						managers.add(manager);
					}
				}
			}
		}
		
		if (managers.size() > 50) {
			updateManagers(managers, municipality);
		}
		else {
			log.error(municipality.getName() + " : only " + managers.size() + " managers found, aborting update on managers");
		}
	}

	/**
	 * The orgunit that the employments of each LOS id are placed in. With a payroll organisation in SOFD, that is
	 * decided by SOFD, and without one the orgunits are found by their tag or by being the LOS unit itself.
	 */
	Map<String, OrgUnit> buildOrgUnitMap(Municipality municipality, List<OrgUnit> orgUnits, Map<String, PayrollMappingEntry> payrollMapping) {
		Map<String, OrgUnit> orgUnitMap = null;

		if (payrollMapping != null) {
			orgUnitMap = new HashMap<String, OrgUnit>();
			for (PayrollMappingEntry entry : payrollMapping.values()) {
				if (entry.getOrgUnitUuid() != null) {
					OrgUnit orgUnit = new OrgUnit();
					orgUnit.setUuid(entry.getOrgUnitUuid());
					orgUnitMap.put(entry.getMasterId(), orgUnit);
				}
			}

			return orgUnitMap;
		}

		if (municipality.isUseOuTags()) {
			List<OrgUnit> filteredOUs = orgUnits.stream()
					.filter(o -> !o.isDeleted() && Objects.equals(o.getMaster(), SOFD_MASTER))
					.collect(Collectors.toList());
			
			orgUnitMap = new HashMap<String, OrgUnit>();
			for (OrgUnit filteredOU : filteredOUs) {
				OrgUnitTag tag = filteredOU.getTags().stream().filter(t -> t.getTag().equals(SOFD_OU_TAG_NAME)).findFirst().orElse(null);
				if (tag != null) {
					for (String losID : tag.getCustomValue().split(";")) {
						orgUnitMap.put(losID, filteredOU);
					}
				}
			}
		}
		else {
			orgUnitMap = orgUnits.stream()
				.filter(o -> !o.isDeleted() && Objects.equals(o.getMaster(), OPUS_MASTER))
				.collect(Collectors.toMap(OrgUnit::getMasterId, Function.identity()));
		}

		return orgUnitMap;
	}

	// With a payroll organisation in SOFD, an employment that SOFD has no orgunit for stays in the orgunit it is
	// already in, and the rest of it is updated as usual. A new employment is left out until SOFD has an orgunit
	OrgUnit orgUnitFor(Map<String, OrgUnit> orgUnitMap, Employment employment, Person person, boolean payrollOrganisation) {
		OrgUnit orgUnit = orgUnitMap.get(employment.getLosId());
		if (orgUnit != null || !payrollOrganisation) {
			return orgUnit;
		}

		Affiliation existing = person.getAffiliations().stream()
			.filter(a -> Objects.equals(a.getMaster(), OPUS_MASTER) && Objects.equals(a.getMasterId(), employment.getEmployeeId()))
			.findFirst()
			.orElse(null);

		if (existing == null || existing.getOrgUnitUuid() == null) {
			return null;
		}

		orgUnit = new OrgUnit();
		orgUnit.setUuid(existing.getOrgUnitUuid());

		return orgUnit;
	}

	/**
	 * The orgunits in the payroll organisation in SOFD by LOS id. A failed call throws, as a run without the mapping
	 * would treat every employment as being without an orgunit.
	 */
	public Map<String, PayrollMappingEntry> getPayrollMapping(Municipality municipality) throws Exception {
        String response = restClientService.getSofdRestClient(municipality)
    		.get()
    		.uri("/payrollorganisation/mapping")
            .retrieve()
            .body(String.class);

        Map<String, PayrollMappingEntry> result = new HashMap<>();
        for (PayrollMappingEntry entry : jsonMapper.readValue(response, PayrollMappingEntry[].class)) {
        	result.put(entry.getMasterId(), entry);
        }

        return result;
	}

	private OpusFilterRulesDTO filterEmployments(List<Employment> employments, Municipality municipality) throws Exception {
		OpusFilterRulesDTO rules = this.getSettings(municipality);

		if (rules.isEnabled()) {
			if (rules.getPositionNames() != null) {
				List<String> lowerCaseRules = new ArrayList<>();
				
				for (String rule : rules.getPositionNames()) {
					lowerCaseRules.add(rule.toLowerCase());
				}
				
				rules.setPositionNames(lowerCaseRules);
			}
			
			for (Iterator<Employment> iterator = employments.iterator(); iterator.hasNext();) {
				Employment employment = iterator.next();
				
				if (rules.getPositionIds() != null && employment.getPositionId() != null && rules.getPositionIds().contains(employment.getPositionId())) {
					iterator.remove();
					continue;
				}

				if (rules.getPositionNames() != null && employment.getPositionName() != null && rules.getPositionNames().contains(employment.getPositionName().toLowerCase())) {
					iterator.remove();
					continue;
				}
			}
		}

		return rules;
	}

	// takes an Employment object, and copies relevant fields to Affiliation, returning true if any fields where updated
	private boolean updateAffiliationFromEmployment(Municipality municipality, Affiliation affiliation, Employment employment, OrgUnit orgUnit) {
		boolean changes = false;
		
		// always set this - as it is just internal transient field for later mapping to update all managers
		affiliation.setManager(employment.isManager());

		if (!Objects.equals(affiliation.getEmploymentTerms(), employment.getEmploymentTerms())) {
			affiliation.setEmploymentTerms(employment.getEmploymentTerms());
			affiliation.setEmploymentTermsText(employment.getEmploymentTermsText());
			
			log.debug(municipality.getName() + " : changes on employmentTerms for employeeId " + employment.getEmployeeId());
			changes = true;
		}
		
		if (!Objects.equals(affiliation.getOrgUnitUuid(), orgUnit.getUuid())) {
			affiliation.setOrgUnitUuid(orgUnit.getUuid());

			log.debug(municipality.getName() + " : changes on orgUnitUuid for employeeId " + employment.getEmployeeId());
			changes = true;
		}
		
		if (!Objects.equals(affiliation.getPayGrade(), employment.getPayGrade())) {
			affiliation.setPayGrade(employment.getPayGrade());
//			affiliation.setPayGradeText(employment.getPayGradeText());
			
			log.debug(municipality.getName() + " : changes on payGrade for employeeId " + employment.getEmployeeId());

			changes = true;
		}

		if (!Objects.equals(affiliation.getPositionId(), employment.getPositionId())) {
			affiliation.setPositionId(employment.getPositionId());
			
			log.debug(municipality.getName() + " : changes on positionId for employeeId " + employment.getEmployeeId());
			changes = true;
		}
		
		if (!Objects.equals(affiliation.getPositionName(), employment.getPositionName())) {
			affiliation.setPositionName(employment.getPositionName());
			
			log.debug(municipality.getName() + " : changes on positionName for employeeId " + employment.getEmployeeId());
			changes = true;
		}

		String startDate = (employment.getStartDate() != null ? employment.getStartDate().toString() : null);
		if (!Objects.equals(affiliation.getStartDate(), startDate)) {
			affiliation.setStartDate(startDate);
			
			log.debug(municipality.getName() + " : changes on startDate for employeeId " + employment.getEmployeeId());

			changes = true;
		}

		String stopDate = (employment.getStopDate() != null ? employment.getStopDate().toString() : null);
		if (Objects.equals(stopDate, "9999-12-31")) {
			stopDate = null;
		}

		if (!Objects.equals(affiliation.getStopDate(), stopDate)) {
			affiliation.setStopDate(stopDate);
			
			log.debug(municipality.getName() + " : changes on stopDate for employeeId " + employment.getEmployeeId());

			changes = true;
		}

		/*
		if (!Objects.equals(affiliation.getSubordinateLevel(), employment.getSubordinateLevel())) {
			affiliation.setSubordinateLevel(employment.getSubordinateLevel());
			changes = true;
		}

		if (!Objects.equals(affiliation.getSuperiorLevel(), employment.getSuperiorLevel())) {
			affiliation.setSuperiorLevel(employment.getSuperiorLevel());
			changes = true;
		}
		
		if (!Objects.equals(affiliation.getWageStep(), employment.getWageStep())) {
			affiliation.setWageStep(employment.getWageStep());
			changes = true;
		}
		*/
		
		if (!Objects.equals(affiliation.getWorkingHoursDenominator(), employment.getWorkingHoursDenominator())) {
			affiliation.setWorkingHoursDenominator(employment.getWorkingHoursDenominator());
			
			log.debug(municipality.getName() + " : changes on workingHoursDenominator for employeeId " + employment.getEmployeeId());

			changes = true;
		}

		if (!Objects.equals(affiliation.getWorkingHoursNumerator(), employment.getWorkingHoursNumerator())) {
			affiliation.setWorkingHoursNumerator(employment.getWorkingHoursNumerator());
			
			log.debug(municipality.getName() + " : changes on workingHoursNumerator for employeeId " + employment.getEmployeeId());

			changes = true;
		}
				
		return changes;
	}

	public OpusFilterRulesDTO getSettings(Municipality municipality) throws Exception {
        String response = restClientService.getSofdRestClient(municipality)
    		.get()
    		.uri("/opusfilters")
            .retrieve()
            .body(String.class);

        if (log.isTraceEnabled()) {
        	log.trace(municipality.getName() + " getSettings : response = " + response);
        }
        
        return jsonMapper.readValue(response, OpusFilterRulesDTO.class);
	}

	public List<Person> getPersons(Municipality municipality) throws Exception {
		List<Person> result = new ArrayList<>();

		long page = 0;
		boolean empty = false;
		String nextOffset = null;

		do {
	        String responseStr = restClientService.getSofdRestClient(municipality)
        		.get()
        		.uri("/v2/persons?size=" + pageSize + "&page=" + page + ((nextOffset != null) ? ("&offset=" + nextOffset) : ""))
	            .retrieve()
	            .body(String.class);

	        if (log.isTraceEnabled()) {
	        	log.trace(municipality.getName() + " getPersons : response = " + responseStr);
	        }

	        PersonsDto2 response = jsonMapper.readValue(responseStr, PersonsDto2.class);

			result.addAll(response.getPersons());
			nextOffset = response.getNextOffset();

			empty = (response.getPersons().size() == 0);			
			page += 1;
		}
		while (!empty);

		return result;
	}

	public List<OrgUnit> getOrgUnits(Municipality municipality) throws Exception {
		List<OrgUnit> result = new ArrayList<>();
		
		long page = 0;
		boolean empty = false;
		String nextOffset = null;

		do {
	        String responseStr = restClientService.getSofdRestClient(municipality)
        		.get()
        		.uri("/v2/orgUnits?size=" + pageSize + "&page=" + page + ((nextOffset != null) ? ("&offset=" + nextOffset) : ""))
	            .retrieve()
	            .body(String.class);

	        if (log.isTraceEnabled()) {
	        	log.trace(municipality.getName() + " getOrgUnits : response = " + responseStr);
	        }

	        OrgUnitsDto2 response = jsonMapper.readValue(responseStr, OrgUnitsDto2.class);

			result.addAll(response.getOrgUnits());
			nextOffset = response.getNextOffset();

			empty = (response.getOrgUnits().size() == 0);			
			page += 1;
		}
		while (!empty);

		return result;
	}

	@SneakyThrows
	public void update(Person person, Municipality municipality) {
		update(person, municipality, null);
	}

	@SneakyThrows
	public void update(Person person, Municipality municipality, PersonState stateBeforeChanges) {
		// OS2sofd rejects a patch when the person was already inactive before the patch, is still inactive after the
		// patch, and the patch does not add/remove users - so there is no point in even attempting the update in that case
		if (stateBeforeChanges != null && !stateBeforeChanges.active() && !isActive(person) && stateBeforeChanges.userCount() == userCount(person)) {
			log.info(municipality.getName() + " : skipping update of inactive person, as the update would not activate them. uuid={}", person.getUuid());
			return;
		}

		log.info(municipality.getName() + " : updating person. name={}, uuid={}", (person.getFirstname() + " " + person.getSurname()), person.getUuid());

		if (log.isTraceEnabled()) {
			log.trace(municipality.getName() + ": payload = " + jsonMapper.writeValueAsString(person));
		}

		try {
	        restClientService.getSofdRestClient(municipality)
	    		.patch()
	    		.uri("/v2/persons/" + person.getUuid())
	    		.body(person)
	            .retrieve()
	            .body(String.class);

	        errorCount = 0;
		}
		catch (HttpClientErrorException.BadRequest ex) {
			// OS2sofd refuses to store changes on a person that is inactive both before and after the patch - that is
			// not an error on our side, and it should not count towards aborting the sync
			if (ex.getResponseBodyAsString().contains(INACTIVE_PERSON_PATCH_ERROR)) {
				log.info(municipality.getName() + " : OS2sofd rejected update of inactive person. uuid={}", person.getUuid());
				return;
			}

			logUpdateFailure(person, municipality, ex);
		}
		catch (Exception ex) {
			logUpdateFailure(person, municipality, ex);
		}
	}

	@SneakyThrows
	private void logUpdateFailure(Person person, Municipality municipality, Exception ex) {
		log.error(municipality.getName() + " : failed to update person - payload: " + jsonMapper.writeValueAsString(person));

		// if we get more than 3 errors in a row, we should throw an exception to stop sync for this municipality, something else is wrong
		if (++errorCount > 3) {
			throw ex;
		}
	}

	// the state of a person in OS2sofd before we start modifying it, needed to evaluate whether OS2sofd will accept a patch
	public record PersonState(boolean active, int userCount) { }

	private Map<String, PersonState> getPersonStates(List<Person> persons) {
		Map<String, PersonState> result = new HashMap<>();

		for (Person person : persons) {
			if (person.getUuid() != null) {
				result.put(person.getUuid(), new PersonState(isActive(person), userCount(person)));
			}
		}

		return result;
	}

	// mirrors PersonService.isActive() in OS2sofd - at least one non-disabled user, or at least one affiliation that
	// has not stopped yet. note that a stop-date is stored as end-of-day in OS2sofd, so an affiliation that stops
	// today still counts as active, both there and here
	private boolean isActive(Person person) {
		if (person.getUsers() != null && person.getUsers().stream().anyMatch(u -> !Boolean.TRUE.equals(u.getDisabled()))) {
			return true;
		}

		if (person.getAffiliations() == null) {
			return false;
		}

		LocalDate today = LocalDate.now();
		for (Affiliation affiliation : person.getAffiliations()) {
			if (affiliation.getStopDate() == null || !LocalDate.parse(affiliation.getStopDate()).isBefore(today)) {
				return true;
			}
		}

		return false;
	}

	// mirrors PersonService.getUsers().size() in OS2sofd, which counts all users, disabled or not
	private int userCount(Person person) {
		return (person.getUsers() != null) ? person.getUsers().size() : 0;
	}

	@SneakyThrows
	public void create(Person person, Municipality municipality) {
		// OS2sofd rejects creation of an inactive person, so there is no point in even attempting to create them -
		// they will be created once OPUS supplies an active affiliation for them
		if (!isActive(person)) {
			log.info(municipality.getName() + " : skipping create of inactive person. name={}", (person.getFirstname() + " " + person.getSurname()));
			return;
		}

		log.info(municipality.getName() + " : creating person. name={}, uuid={}", (person.getFirstname() + " " + person.getSurname()), person.getUuid());

		if (log.isTraceEnabled()) {
			log.trace(municipality.getName() + ": payload = " + jsonMapper.writeValueAsString(person));
		}

		try {
	        restClientService.getSofdRestClient(municipality)
	    		.post()
	    		.uri("/v2/persons")
	    		.body(person)
	            .retrieve()
	            .body(String.class);

	        errorCount = 0;
		}
		catch (HttpClientErrorException.BadRequest ex) {
			// same as on update - OS2sofd refusing to store an inactive person is not an error on our side,
			// and it should not count towards aborting the sync
			if (ex.getResponseBodyAsString().contains(INACTIVE_PERSON_CREATE_ERROR)) {
				log.info(municipality.getName() + " : OS2sofd rejected create of inactive person. name={}", (person.getFirstname() + " " + person.getSurname()));
				return;
			}

			logCreateFailure(person, municipality, ex);
		}
		catch (Exception ex) {
			logCreateFailure(person, municipality, ex);
		}
	}

	@SneakyThrows
	private void logCreateFailure(Person person, Municipality municipality, Exception ex) {
		log.error(municipality.getName() + " : failed to create person - payload: " + jsonMapper.writeValueAsString(person));

		// if we get more than 3 errors in a row, we should throw an exception to stop sync for this municipality, something else is wrong
		if (++errorCount > 3) {
			throw ex;
		}
	}
	
	@SneakyThrows
	public void updateManagers(List<Manager> managers, Municipality municipality) {
		log.info(municipality.getName() + " : updating managers. size={}", managers.size());

		if (log.isTraceEnabled()) {
			log.trace(municipality.getName() + ": payload = " + jsonMapper.writeValueAsString(managers));
		}
		
        restClientService.getSofdRestClient(municipality)
    		.post()
    		.uri("/orgunitmanager/externalUpdate?fullSync=true")
    		.body(managers)
            .retrieve()
            .body(String.class);
	}
}

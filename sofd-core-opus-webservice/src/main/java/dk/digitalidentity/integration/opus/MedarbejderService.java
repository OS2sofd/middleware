package dk.digitalidentity.integration.opus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import dk.digitalidentity.dao.employment.Employment;
import dk.digitalidentity.dao.employment.EmploymentService;
import dk.digitalidentity.dao.municipality.Municipality;
import dk.digitalidentity.integration.opus.model.Aktiviteter;
import dk.digitalidentity.integration.opus.model.Arbejdstid;
import dk.digitalidentity.integration.opus.model.Egenskaber;
import dk.digitalidentity.integration.opus.model.Identifikator;
import dk.digitalidentity.integration.opus.model.Kommunikation;
import dk.digitalidentity.integration.opus.model.LaesResultat;
import dk.digitalidentity.integration.opus.model.ListInput;
import dk.digitalidentity.integration.opus.model.Loenindplacering;
import dk.digitalidentity.integration.opus.model.Organisation;
import dk.digitalidentity.integration.opus.model.Persondata;
import dk.digitalidentity.integration.opus.model.RegistreringFraFilter;
import dk.digitalidentity.integration.opus.model.SoapEnvelopeRequest;
import dk.digitalidentity.integration.opus.model.SoapEnvelopeResponse;
import dk.digitalidentity.integration.opus.model.VirkningFraFilter;
import dk.digitalidentity.service.RestClientService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MedarbejderService {
    private final RestClientService restClientService;
    private final EmploymentService employmentService;

	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
    private static final List<String> DEFAULT_DATA_CATEGORIES = List.of( "0001", "0002", "0007", "0105", "9001", "9039" );
    private static final List<String> ONLY_ACTIVITIES = List.of( "0000" );
    private static final int OPUS_MAX_ATTEMPTS = 3;
    private static final long OPUS_RETRY_DELAY_MILLIS = 5000;
    private static final XmlMapper xmlMapper = XmlMapper.builder().build();

    private record ThinEmployment(LocalDate startDate, LocalDate stopDate, boolean future) { }
    private record FullEmployment(String employeeId, String losId, LocalDate startDate, LocalDate stopDate, String employmentTerms, String positionName, String positionId, boolean manager, String cpr, String firstname, String surname, Double workingHoursNumerator, Double WorkingHoursDenominator, String userId, String payGrade) { }

	// TODO: combine/refactor code with fullSync
	public List<Employment> deltaSync(Municipality municipality, LocalDateTime lastSync) {
		log.info(municipality.getName() + " : starting delta sync");

		try {
	    	long tick = System.currentTimeMillis();

			List<Employment> result = new ArrayList<>();

			// find activity changes, then read full history on those activities (if any)
	    	Map<String, List<Aktiviteter>> activityMap = getAllActivities(municipality, lastSync, null);
	    	if (activityMap.size() == 0) {
	    		log.info(municipality.getName() + " : no changes");
	    		return result;
	    	}

	    	activityMap = getAllActivities(municipality, null, activityMap.keySet());

	    	Map<String, ThinEmployment> activeEmployments = filter(municipality, activityMap, new HashSet<>());
	
	    	List<FullEmployment> fullEmployments = readDetails(municipality, activeEmployments);
	    	List<Employment> employments = new ArrayList<>();
	    	for (FullEmployment fullEmployment : fullEmployments) {
	    		Employment employment = toEmployment(municipality, fullEmployment);
	    		employments.add(employment);
	    	}
	
	    	List<Employment> toUpdate = new ArrayList<Employment>();
	    	List<Employment> toCreate = new ArrayList<Employment>();

	    	// update/create
	    	for (Employment employment : employments) {
	    		//Employment currentEmployment = currentEmploymentsMap.get(employment.getEmployeeId());
	    		Employment currentEmployment = employmentService.getByCvrAndEmployeeId(municipality.getCvr(), employment.getEmployeeId());
	
	    		if (currentEmployment != null) {
	        		boolean changed = updateAffiliationFields(municipality, currentEmployment, employment);

	    			if (changed) {
	    				currentEmployment.setLastUpdated(employment.getLastUpdated());
	    				toUpdate.add(currentEmployment);
	    			}
	    		}
	    		else {
	    			toCreate.add(employment);
	    		}
	    	}

	    	if (toCreate.size() > 0) {
	    		log.info(municipality.getName() + " : saving " + toCreate.size() + " new employments");
	    		employmentService.saveAll(toCreate);
	    		
	    		result.addAll(toCreate);
	    	}
	
	    	if (toUpdate.size() > 0) {
	    		log.info(municipality.getName() + " : updating " + toUpdate.size() + " existing employments");
	    		employmentService.saveAll(toUpdate);
	    		
	    		result.addAll(toUpdate);
	    	}
	
			log.info(municipality.getName() + " : completed delta sync in " + (System.currentTimeMillis() - tick) + "ms");
			
			return result;
		}
		catch (Exception ex) {
			log.error(municipality.getName() + " : Failed to synchronize (delta)", ex);
		}

		return null;
	}

	public long fullSync(Municipality municipality) {
		log.info(municipality.getName() + " : starting full sync");

		long maxEmployeeId = 0;

		try {
	    	long tick = System.currentTimeMillis();

	    	// pull existing employments from DB, and map into lookup map (we need it early, so we can add existing ones to the activity-lookup
	    	List<Employment> currentEmployments = employmentService.getByCvr(municipality.getCvr());
	    	Map<String, Employment> currentEmploymentsMap = currentEmployments.stream().collect(Collectors.toMap(Employment::getEmployeeId, Function.identity()));
	    	Map<String, List<Aktiviteter>> activityMap = getAllActivities(municipality, null, null);	    	
	    	Map<String, ThinEmployment> activeEmployments = filter(municipality, activityMap, currentEmploymentsMap.keySet());
	    	List<FullEmployment> fullEmployments = readDetails(municipality, activeEmployments);
	    	
	    	List<Employment> employments = new ArrayList<>();
	    	for (FullEmployment fullEmployment : fullEmployments) {
	    		Employment employment = toEmployment(municipality, fullEmployment);
	    		employments.add(employment);

	    		long candidate = Long.parseLong(employment.getEmployeeId());
	    		if (candidate > maxEmployeeId) {
	    			maxEmployeeId = candidate;
	    		}
	    	}

	    	Set<String> employmentsSet = employments.stream().map(e -> e.getEmployeeId()).collect(Collectors.toSet());
	    	
	    	List<Employment> toUpdate = new ArrayList<Employment>();
	    	List<Employment> toCreate = new ArrayList<Employment>();
	    	List<Employment> toDelete = new ArrayList<Employment>();

	    	// update/create
	    	for (Employment employment : employments) {
	    		Employment currentEmployment = currentEmploymentsMap.get(employment.getEmployeeId());

	    		if (currentEmployment != null) {
	        		boolean changed = updateAffiliationFields(municipality, currentEmployment, employment);

	    			if (changed) {
	    				currentEmployment.setLastUpdated(employment.getLastUpdated());
	    				toUpdate.add(currentEmployment);
	    			}
	    		}
	    		else {
	    			toCreate.add(employment);
	    		}
	    	}
	    	
	    	// delete
	    	for (Employment currentEmployment : currentEmployments) {
	    		if (!employmentsSet.contains(currentEmployment.getEmployeeId())) {
	    			log.debug(municipality.getName() + " : Deleting " + currentEmployment.getEmployeeId());
	    			toDelete.add(currentEmployment);
	    		}
	    	}
	    	
	    	if (toCreate.size() > 0) {
	    		log.info(municipality.getName() + " : saving " + toCreate.size() + " new employments");
	    		employmentService.saveAll(toCreate);    		
	    	}

	    	if (toUpdate.size() > 0) {
	    		log.info(municipality.getName() + " : updating " + toUpdate.size() + " existing employments");
	    		employmentService.saveAll(toUpdate);
	    	}

	    	if (toDelete.size() > 0) {
	    		log.warn(municipality.getName() + " : found " + toDelete.size() + " employments in DB that no longer exists in OPUS, will delete from DB: " + String.join(", ", toDelete.stream().map(e -> e.getEmployeeId()).collect(Collectors.toSet())));
	    		employmentService.deleteAll(toDelete);
	    	}

			log.info(municipality.getName() + " : completed full sync in " + (System.currentTimeMillis() - tick) + "ms");
		}
		catch (Exception ex) {
			log.error(municipality.getName() + " : Failed to synchronize", ex);

			return -1;
		}
		
		return maxEmployeeId;
	}

	// takes an employment from the DB (current) and compares against a fresh from OPUS, and updates the DB version
	// with changes, and returns true if anything changed
	private boolean updateAffiliationFields(Municipality municipality, Employment currentEmployment, Employment employment) {
		boolean changed = false;
		
		if (!Objects.equals(currentEmployment.getCpr(), employment.getCpr())) {
			log.debug(municipality.getName() + " : Change on cpr detected on " + employment.getEmployeeId());
			currentEmployment.setCpr(employment.getCpr());
			changed = true;
		}
		
		if (!Objects.equals(currentEmployment.getEmploymentTerms(), employment.getEmploymentTerms())) {
			log.debug(municipality.getName() + " : Change on employmentTerms detected on " + employment.getEmployeeId());
			currentEmployment.setEmploymentTerms(employment.getEmploymentTerms());
			currentEmployment.setEmploymentTermsText(employment.getEmploymentTermsText());
			changed = true;
		}
		
		if (!Objects.equals(currentEmployment.getFirstname(), employment.getFirstname())) {
			log.debug("Change on firstname detected on " + employment.getEmployeeId());
			currentEmployment.setFirstname(employment.getFirstname());
			changed = true;
		}
		
		if (!Objects.equals(currentEmployment.getSurname(), employment.getSurname())) {
			log.debug(municipality.getName() + " : Change on surname detected on " + employment.getEmployeeId());
			currentEmployment.setSurname(employment.getSurname());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getLosId(), employment.getLosId())) {
			log.debug(municipality.getName() + " : Change on losid detected on " + employment.getEmployeeId());
			currentEmployment.setLosId(employment.getLosId());
			changed = true;
		}

		if (currentEmployment.isManager() != employment.isManager()) {
			log.debug(municipality.getName() + " : Change on manager detected on " + employment.getEmployeeId());
			currentEmployment.setManager(employment.isManager());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getPayGrade(), employment.getPayGrade())) {
			log.debug(municipality.getName() + " : Change on paygrade detected on " + employment.getEmployeeId());
			currentEmployment.setPayGrade(employment.getPayGrade());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getPositionId(), employment.getPositionId())) {
			log.debug(municipality.getName() + " : Change on positionId detected on " + employment.getEmployeeId());
			currentEmployment.setPositionId(employment.getPositionId());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getPositionName(), employment.getPositionName())) {
			log.debug(municipality.getName() + " : Change on positionName detected on " + employment.getEmployeeId());
			currentEmployment.setPositionName(employment.getPositionName());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getUserId(), employment.getUserId())) {
			log.debug(municipality.getName() + " : Change on userId detected on " + employment.getEmployeeId());
			currentEmployment.setUserId(employment.getUserId());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getWorkingHoursDenominator(), employment.getWorkingHoursDenominator())) {
			log.debug(municipality.getName() + " : Change on workingHoursDenominator detected on " + employment.getEmployeeId());
			currentEmployment.setWorkingHoursDenominator(employment.getWorkingHoursDenominator());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getWorkingHoursNumerator(), employment.getWorkingHoursNumerator())) {
			log.debug(municipality.getName() + " : Change on workingHoursNumerator detected on " + employment.getEmployeeId());
			currentEmployment.setWorkingHoursNumerator(employment.getWorkingHoursNumerator());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getStartDate(), employment.getStartDate())) {
			log.debug(municipality.getName() + " : Change on startDate detected on " + employment.getEmployeeId());
			currentEmployment.setStartDate(employment.getStartDate());
			changed = true;
		}

		if (!Objects.equals(currentEmployment.getStopDate(), employment.getStopDate())) {
			log.debug(municipality.getName() + " : Change on stopDate detected on " + employment.getEmployeeId());
			currentEmployment.setStopDate(employment.getStopDate());
			changed = true;
		}
		
		return changed;
	}

	@SneakyThrows
    private List<FullEmployment> readDetails(Municipality municipality, Map<String, ThinEmployment> activeEmployments) {
    	List<FullEmployment> employments = new ArrayList<>();

    	// need to know what today is, so we can find the data closest to today
    	LocalDate today = LocalDate.now();
    	LocalDate yesterday = LocalDate.now().minusDays(1);
    	
    	// but we want to read data up to 3 months old, in case we have someone who is stopped
    	LocalDateTime startDayThreeMonthsAgo = LocalDate.now().minusDays(90).atStartOfDay();

    	// convert into sets of 200 each, so we do not overload the OPUS interface with two many employeeIds
    	Set<Set<String>> blocks = convertToBlocks(activeEmployments.keySet());

    	long tick = System.currentTimeMillis();

    	int counter = 0, ccounter = 0;
    	for (Set<String> ids : blocks) {
    		counter++;
    		ccounter += ids.size();
    		
    		if (counter % 5 == 0) {
    			log.info(municipality.getName() + " : read " + ccounter + " employee details");
    		}

    		SoapEnvelopeRequest request = buildListRequest(municipality.getMunicipalityCode(), ids, startDayThreeMonthsAgo, null, DEFAULT_DATA_CATEGORIES);
    		
	        if (log.isTraceEnabled()) {
	        	log.trace(municipality.getName() + " : readDetails request = " + xmlMapper.writeValueAsString(request));
	        }
	        
	        String response = postToOpus(municipality, request, "readDetails on block " + counter + " of " + blocks.size());

	        if (log.isTraceEnabled()) {
	        	log.trace(municipality.getName() + " readDetails : response = " + response);
	        }
	        
	        SoapEnvelopeResponse soapResponse = xmlMapper.readValue(response, SoapEnvelopeResponse.class);

	        if (Objects.equals(soapResponse.getBody().getListOutput().getStandardRetur().getStatusKode(), "0")) {
		        for (LaesResultat readResult : soapResponse.getBody().getListOutput().getLaesResultater()) {
		        	String employeeId = readResult.getMedarbejderRef().getUrnIdentifikator().substring("URN:OIO:KMD:LPE:MEDARBEJDERNR:".length()).replaceFirst("^0+", "");
		        	
		        	OrganisationRecord orgRecord = null;
		        	PersonRecord personRecord = null;
		        	WorkRecord workRecord = null;
		        	String userId = null;
		        	String payGrade = null;
			        
		        	if (readResult.getRegistrering() != null && readResult.getRegistrering().getAttributListe() != null && readResult.getRegistrering().getAttributListe().getEgenskaber() != null) {
		        		Egenskaber attributes = readResult.getRegistrering().getAttributListe().getEgenskaber();

		        		orgRecord = extractOrganisation(municipality, employeeId, today, attributes);
		        		personRecord = extractPersonRecord(municipality, employeeId, today, attributes);
		        		workRecord = extractWorkRecord(municipality, employeeId, today, attributes);
		        		userId = extractOpusUserId(municipality, employeeId, today, attributes);
		        		payGrade = extractPayGrade(municipality, employeeId, today, attributes);
		        	}

		        	if (orgRecord == null || orgRecord.losId() == null || orgRecord.employmentTerms() == null || orgRecord.positionName() == null) {
		        		log.warn(municipality.getName() +  " : Employee has missing orgData - cannot store: " + employeeId);
		        	}
		        	else if (personRecord == null || personRecord.cpr() == null || personRecord.firstname() == null || personRecord.surname() == null) {
		        		log.warn(municipality.getName() +  " : Employee has missing personData - cannot store: " + employeeId);		        		
		        	}
		        	else {
		        		ThinEmployment employment = activeEmployments.get(employeeId);
		        		
		        		// we do NOT store the userId for ended employments
		        		if (employment.stopDate() != null && employment.stopDate().isBefore(yesterday)) {
		        			userId = null;
		        		}
		        		
		        		FullEmployment fullEmployment = new FullEmployment(employeeId, orgRecord.losId(), employment.startDate(), employment.stopDate(), orgRecord.employmentTerms(), orgRecord.positionName(), orgRecord.positionId(), orgRecord.manager(), personRecord.cpr(), personRecord.firstname(), personRecord.surname(), (workRecord != null) ? workRecord.workingHoursNumerator() : null, (workRecord != null) ? workRecord.workingHoursDenominator() : null, userId, payGrade);
	
		        		employments.add(fullEmployment);
		        	}
		        }
	        }
	        else {
	        	log.warn(municipality.getName() + " : readDetails request = " + xmlMapper.writeValueAsString(request));
	        	log.error(municipality.getName() + " : Failed with status = " + soapResponse.getBody().getListOutput().getStandardRetur().getStatusKode() + " and message = " + soapResponse.getBody().getListOutput().getStandardRetur().getFejlbeskedTekst());
	        	
	        	throw new RuntimeException(municipality.getName() + " : Unexpected error during reading of data from OPUS");
	        }
    	}

    	log.info(municipality.getName() + " : read all details on " + activeEmployments.size() + " employements in " + (System.currentTimeMillis() - tick) + "ms");
    	
    	return employments;
	}

	private Set<Set<String>> convertToBlocks(Set<String> employeeIds) {
    	Set<Set<String>> blocks = new HashSet<>();
    	Set<String> currentBlock = new HashSet<>();

    	for (String item : employeeIds) {
    	    currentBlock.add(item);
    	    if (currentBlock.size() == 200) {
    	        blocks.add(currentBlock);
    	        currentBlock = new HashSet<>();
    	    }
    	}

    	if (!currentBlock.isEmpty()) {
    	    blocks.add(currentBlock);
    	}

    	return blocks;
	}

	@SneakyThrows
	private Map<String, ThinEmployment> filter(Municipality municipality, Map<String, List<Aktiviteter>> activityMap, Set<String> existingEmployeeIds) {
    	Map<String, ThinEmployment> result = new HashMap<String, ThinEmployment>();

    	LocalDate now = LocalDate.now();
    	LocalDate threeMonthsAgo = LocalDate.now().minusMonths(3);

		for (String employeeId : new HashSet<String>(activityMap.keySet())) {
			List<Aktiviteter> activities = activityMap.get(employeeId);
			boolean employeed = false;

			// ensure we get the oldest first
			activities.sort(Comparator.comparing(Aktiviteter::getGyldighedsstart));
			
			LocalDate startDate = null;
			LocalDate endDate = null;

			for (Aktiviteter activity : activities) {
				switch (activity.getAktivitetsart()) {
					case "TP": // tjenestemandspension?
					case "TS": // ???
					case "TF": // ???
						// filter these out
						break;
					case "81": // ansættelse
						if (startDate != null) {
							log.warn(municipality.getName() + " : employment " + employeeId + " get reused");

							// check if we should skip this one
							LocalDate newStartDate = LocalDate.parse(activity.getGyldighedsstart());
							if (newStartDate.isAfter(now) && (endDate == null || endDate.isAfter(newStartDate))) {
								log.error(municipality.getName() + " : employment " + employeeId + " has a 81 (new employment) registration in the future while still active in current employment");
								break;
							}
						}

						// new employment, so it supersedes any previous start-date
						startDate = LocalDate.parse(activity.getGyldighedsstart());
						endDate = LocalDate.parse(activity.getGyldighedsstop());
						
						employeed = true;
						break;
					case "83": // fratrædelse
						employeed = false;

						// if no start-date already present, then we don't have an employment to end, so skip
						if (startDate == null) {
							log.warn(municipality.getName() + " : employment " + employeeId + " got termination without prior activation");
							break;
						}

						// end-date for the current employment i actually the day before
						endDate = LocalDate.parse(activity.getGyldighedsstart()).minusDays(1);						
						break;
					default:
						// 0 fratrådt
						// 1 inaktiv
						// 2 pensionist
						// 3 aktiv
						if (Objects.equals("3", activity.getStatusBeskaeftigelse())) {
							// still active, so extend end-date (could be an update of end-date)
							endDate = LocalDate.parse(activity.getGyldighedsstop());
							
							// if no start-date already present, or employment was stopped earlier, then set the new startDate
							if (startDate == null || !employeed) {
								startDate = LocalDate.parse(activity.getGyldighedsstart());
								employeed = true;
							}
						}
						else {
							// we only care about these registrations, if the user is actually already employed
							if (startDate != null) {
								// in this case it is likely the day before as in the "83" case above
								endDate = LocalDate.parse(activity.getGyldighedsstop()).minusDays(1);
							}
						}
						break;
				}    			
			}
			
			if (startDate == null && endDate != null) {
				log.warn(municipality.getName() + " : employeeId has no startDate " + employeeId);
			}

			// we always pull data on existing employees - another batchjob removes those where stop-date is old enough, so we eventually do not lookup on them			
			if (existingEmployeeIds.contains(employeeId) || (startDate != null && (endDate == null || endDate.isAfter(threeMonthsAgo)))) {
				result.put(employeeId, new ThinEmployment(startDate, endDate, false));
			}
			else {
				activityMap.remove(employeeId);
			}
		}
		
		return result;
    }
    
    @SneakyThrows
    private Map<String, List<Aktiviteter>> getAllActivities(Municipality municipality, LocalDateTime since, Set<String> employeeIds) {
    	Map<String, List<Aktiviteter>> result = new HashMap<String, List<Aktiviteter>>();

    	long current = 0;
    	long lowerTreshold = municipality.getLowerThreshold();
    	long upperTreshold = municipality.getUpperThreshold();
    	boolean more = true;
    	boolean canStop = false;
    	boolean init = false;
    	
    	Iterator<Set<String>> blocksIterator = null;
    	if (employeeIds != null) {
    		blocksIterator = convertToBlocks(employeeIds).iterator();
    	}
 
    	while (more) {
    		Set<String> collection = null;
    		String interval = null;
    		if (blocksIterator == null) {
	    		interval = "1-" + lowerTreshold;
	    		if (!init) {
	    			init = true;
	    			current = lowerTreshold;
	    		}
	    		else {
	    			interval = (current + 1) + "-" + (current + 2000);
	    			current = current + 2000;
	    		}

	    		// are we allowed to stop if we reach the end of data?
		        if (current > upperTreshold) {
		        	canStop = true;
		        }
		        
		        collection = Collections.singleton(interval);
    		}
    		else {
    			collection = blocksIterator.next();
    			interval = collection.size() + " employments";
    			
    			if (!blocksIterator.hasNext()) {
    				more = false;
    			}
    		}

    		long tick = System.currentTimeMillis();

	        SoapEnvelopeRequest request = buildListRequest(municipality.getMunicipalityCode(), collection, null, since, ONLY_ACTIVITIES);

	        if (log.isTraceEnabled()) {
	        	log.trace(municipality.getName() + " : getAllActivities request = " + xmlMapper.writeValueAsString(request));
	        }
	        
	        String response = restClientService.getOpusRestClient(municipality).post()
	            .body(request)
	            .retrieve()
	            .body(String.class);
	
	        if (log.isTraceEnabled()) {
	        	log.trace(municipality.getName() + " : getAllActivities response = " + response);
	        }
	        
	        SoapEnvelopeResponse soapResponse = xmlMapper.readValue(response, SoapEnvelopeResponse.class);

	        log.info(municipality.getName() + " : took " + (System.currentTimeMillis() - tick) + "ms to read " + interval);
	        
	        if (Objects.equals(soapResponse.getBody().getListOutput().getStandardRetur().getStatusKode(), "0")) {
		        for (LaesResultat readResult : soapResponse.getBody().getListOutput().getLaesResultater()) {
		        	String employeeId = readResult.getMedarbejderRef().getUrnIdentifikator().substring("URN:OIO:KMD:LPE:MEDARBEJDERNR:".length()).replaceFirst("^0+", "");
		        	
		        	if (readResult.getRegistrering() != null &&
		        		readResult.getRegistrering().getAttributListe() != null &&
		        		readResult.getRegistrering().getAttributListe().getEgenskaber() != null &&
		        		readResult.getRegistrering().getAttributListe().getEgenskaber().getAktiviteter() != null) {
		        		result.put(employeeId, readResult.getRegistrering().getAttributListe().getEgenskaber().getAktiviteter());
		        	}
		        }
	        }
	        else if (Objects.equals(soapResponse.getBody().getListOutput().getStandardRetur().getStatusKode(), "1")) {
	        	// we don't care about this for delta, as we see it often in delta runs
	        	if (since == null) {
	        		log.warn(municipality.getName() + " : No data available in interval " + interval);
	        	}

	        	if (canStop) {
	        		more = false;
	        	}
	        }
	        else {
	        	log.warn(municipality.getName() + " : getAllActivities request = " + xmlMapper.writeValueAsString(request));
	        	log.error(municipality.getName() + " : Failed with status = " + soapResponse.getBody().getListOutput().getStandardRetur().getStatusKode() + " and message = " + soapResponse.getBody().getListOutput().getStandardRetur().getFejlbeskedTekst());
	        	
	        	throw new RuntimeException(municipality.getName() + " : Unexpected error during reading of data from OPUS");
	        }
    	}
    	
    	return result;
    }

	// the OPUS gateway occasionally answers 5xx (typically 502 "Unexpected EOF at target") on a single request,
	// and without a retry that would throw away the entire run for the municipality
	private String postToOpus(Municipality municipality, SoapEnvelopeRequest request, String context) throws InterruptedException {
		for (int attempt = 1;; attempt++) {
			try {
				return restClientService.getOpusRestClient(municipality).post()
					.body(request)
					.retrieve()
					.body(String.class);
			}
			catch (HttpServerErrorException | ResourceAccessException ex) {
				if (attempt >= OPUS_MAX_ATTEMPTS) {
					log.error(municipality.getName() + " : " + context + " failed on all " + OPUS_MAX_ATTEMPTS + " attempts");

					throw ex;
				}

				log.warn(municipality.getName() + " : " + context + " failed on attempt " + attempt + " (" + ex.getMessage() + "), retrying in " + OPUS_RETRY_DELAY_MILLIS + "ms");

				Thread.sleep(OPUS_RETRY_DELAY_MILLIS);
			}
		}
	}

    private SoapEnvelopeRequest buildListRequest(String municipalityCode, Set<String> employeeIds, LocalDateTime virkningFrom, LocalDateTime registrationFrom, List<String> dataCategories) {
        Identifikator modtagerRef = new Identifikator("urn:oio:kmd:lpe:modtager:" + municipalityCode);
        
        List<Identifikator> medarbejderRefs = new ArrayList<Identifikator>();
        for (String employeeId : employeeIds) {
        	Identifikator medarbejderRef = new Identifikator("urn:oio:kmd:lpe:medarbejder:" + employeeId);
        	medarbejderRefs.add(medarbejderRef);
        }

        RegistreringFraFilter registrationFilter = null;
        VirkningFraFilter virkningFilter = null;
        		
        if (registrationFrom != null) {
	        String formattedDateTime = registrationFrom.atZone(java.time.ZoneId.systemDefault()).format(DATE_TIME_FORMATTER);
	        registrationFilter = new RegistreringFraFilter(formattedDateTime, false);
        }

        if (virkningFrom != null) {
	        String formattedDateTime = virkningFrom.atZone(java.time.ZoneId.systemDefault()).format(DATE_TIME_FORMATTER);
	        virkningFilter = new VirkningFraFilter(formattedDateTime, false);
        }

        ListInput listInput = new ListInput(modtagerRef, medarbejderRefs, registrationFilter, virkningFilter, dataCategories);

        return new SoapEnvelopeRequest(listInput);
    }

	private record WorkRecord(Double workingHoursNumerator, Double workingHoursDenominator) { };
	private WorkRecord extractWorkRecord(Municipality municipality, String employeeId, LocalDate today, Egenskaber attributes) {
		Double workingHoursNumerator = null, workingHoursDenominator = null;

		if (attributes.getArbejdstid() != null) {
			// ensure we get the oldest first
			attributes.getArbejdstid().sort(Comparator.comparing(Arbejdstid::getGyldighedsstart));

			Arbejdstid current = null;
			for (Arbejdstid arbejdsTid : attributes.getArbejdstid()) {
				if (current == null) {
					current = arbejdsTid;
				}
				else {
    				LocalDate start = LocalDate.parse(arbejdsTid.getGyldighedsstart());
    				if (start.isBefore(today) || start.equals(today)) {
    					current = arbejdsTid;
    				}
    				else {
    					log.debug(municipality.getName() + " : employee " + employeeId + " has arbejdsTid change in the future");
    				}
				}
			}
			
			if (current != null && StringUtils.hasText(current.getTimetalTaeller()) && StringUtils.hasText(current.getTimetalNaevner())) {
				workingHoursNumerator = Double.parseDouble(current.getTimetalTaeller()) / 1000;
				workingHoursDenominator = Double.parseDouble(current.getTimetalNaevner()) / 1000;
			}
		}
		else {
			log.debug(municipality.getName() + " : No arbejdstid for employeeId: " + employeeId);
		}
		
		return new WorkRecord(workingHoursNumerator, workingHoursDenominator);
	}
	
	private record PersonRecord(String cpr, String firstname, String surname) { };
	private PersonRecord extractPersonRecord(Municipality municipality, String employeeId, LocalDate today, Egenskaber attributes) {
		String cpr = null, firstname = null, surname = null;

		if (attributes.getPersondata() != null) {
			// ensure we get the oldest first
			attributes.getPersondata().sort(Comparator.comparing(Persondata::getGyldighedsstart));

			Persondata current = null;
			for (Persondata personData : attributes.getPersondata()) {
				if (current == null) {
					current = personData;
				}
				else {
    				LocalDate start = LocalDate.parse(personData.getGyldighedsstart());
    				if (start.isBefore(today) || start.equals(today)) {
    					current = personData;
    				}
    				else {
    					log.debug(municipality.getName() + " : employee " + employeeId + " has personData change in the future");
    				}
				}
			}
			
			if (current != null) {
				cpr = current.getCprNummer();
				firstname = current.getFornavn();
				surname = current.getEfternavn();
			}
		}
		else {
			log.warn(municipality.getName() + " : No personData for employeeId: " + employeeId);
		}
		
		return new PersonRecord(cpr, firstname, surname);
	}

	private record OrganisationRecord(String losId, String employmentTerms, String positionName, String positionId, boolean manager) { };
    private OrganisationRecord extractOrganisation(Municipality municipality, String employeeId, LocalDate today, Egenskaber attributes) {
    	String losId = null, employmentTerms = null, positionName = null, positionId = null;
    	boolean manager = false;

		if (attributes.getOrganisation() != null) {
			// ensure we get the oldest first
			attributes.getOrganisation().sort(Comparator.comparing(Organisation::getGyldighedsstart));

			Organisation current = null;
			for (Organisation organisation : attributes.getOrganisation()) {
				if (current == null) {
					current = organisation;
				}
				else {
    				LocalDate start = LocalDate.parse(organisation.getGyldighedsstart());
    				if (start.isBefore(today) || start.equals(today)) {
    					current = organisation;
    				}
    				else {
    					log.debug(municipality.getName() + " : employee " + employeeId + " has organisation change in the future");
    				}
				}
				
				// we keep the latest non-null version of each field
				if (current != null) {
					if (current.getStillingTekst() != null) {
						positionName = current.getStillingTekst();
					}

					if (current.getStilling() != null) {
						positionId = current.getStilling();
					}

					if (current.getOrganisationsenhed() != null) {
						losId = current.getOrganisationsenhed().replaceFirst("^0+",  "");
					}
					
					if (current.getAnsaettelsesforhold() != null) {
						employmentTerms = current.getAnsaettelsesforhold();
					}
				}				
			}

			// but manager is only the latest information, anything else is irrelevant
			if (current != null && current.getLedermarkering() != null) {
				manager = !Objects.equals("0", current.getLedermarkering().trim());
			}
		}
		else {
			log.warn(municipality.getName() + " : No organisation for employeeId: " + employeeId);
		}
		
		return new OrganisationRecord(losId, employmentTerms, positionName, positionId, manager);
	}
    
	private String extractOpusUserId(Municipality municipality, String employeeId, LocalDate today, Egenskaber attributes) {
		String userId = null;
		
		if (attributes.getKommunikation() != null) {
			boolean hasItUser = false;
			String opusUserId = null;

			for (Kommunikation kommunikation : attributes.getKommunikation()) {
				switch (kommunikation.getKommunikationsart()) {
					case "9905": // it-bruger checkbox
						if ("IT Bruger".equalsIgnoreCase(kommunikation.getKommunikationsID())) {
							hasItUser = true;
						}
						break;
					case "0001": // brugernavn
						boolean stopped = false;

						if (StringUtils.hasText(kommunikation.getGyldighedsstop())) {
							try {
								LocalDate stopDate = LocalDate.parse(kommunikation.getGyldighedsstop());
								if (stopDate.isBefore(LocalDate.now())) {
									stopped = true;
								}
							}
							catch (Exception ex) {
								log.warn(municipality.getName() + " : Failed to parse: " + kommunikation.getGyldighedsstop() + " for " + employeeId);
							}
							
						}
						
						if (!stopped) {
							opusUserId = kommunikation.getKommunikationsID();
						}
						break;
				}
			}

			if (hasItUser && StringUtils.hasText(opusUserId)) {
				userId = opusUserId;
			}
		}
		else {
			log.debug(municipality.getName() + " : No infotype 105 for employeeId: " + employeeId);
		}

		return userId;
	}

	private String extractPayGrade(Municipality municipality, String employeeId, LocalDate today, Egenskaber attributes) {
		String payGrade = null;
		
		if (attributes.getLoenindplacering() != null) {
			// ensure we get the oldest first
			attributes.getLoenindplacering().sort(Comparator.comparing(Loenindplacering::getGyldighedsstart));

			Loenindplacering current = null;
			for (Loenindplacering loenindplacering : attributes.getLoenindplacering()) {
				if (current == null) {
					current = loenindplacering;
				}
				else {
    				LocalDate start = LocalDate.parse(loenindplacering.getGyldighedsstart());
    				if (start.isBefore(today) || start.equals(today)) {
    					current = loenindplacering;
    				}
    				else {
    					log.debug(municipality.getName() + " : employee " + employeeId + " has Loenindplacering change in the future");
    				}
				}
			}
			
			if (current != null) {
				payGrade = current.getLoenklassenummer();
			}
		}
		else {
			log.debug(municipality.getName() + " : No lønindplacering for employeeId: " + employeeId);
		}
		
		return payGrade;
	}
	
    private Employment toEmployment(Municipality municipality, FullEmployment fullEmployment) {
		Employment employment = new Employment();
		employment.setCpr(fullEmployment.cpr());
		employment.setCvr(municipality.getCvr());
		employment.setEmployeeId(fullEmployment.employeeId());
		employment.setEmploymentTerms(fullEmployment.employmentTerms());
		switch (employment.getEmploymentTerms()) {
			case "00":
				employment.setEmploymentTermsText(municipality.getEmploymentTerm00());
				break;
			case "01":
				employment.setEmploymentTermsText(municipality.getEmploymentTerm01());
				break;
			case "03":
				employment.setEmploymentTermsText(municipality.getEmploymentTerm03());
				break;
			default:
				employment.setEmploymentTermsText("Ikke defineret");
				break;
		}

		employment.setFirstname(fullEmployment.firstname());
		employment.setLosId(fullEmployment.losId());
		employment.setManager(fullEmployment.manager());
		employment.setPayGrade(fullEmployment.payGrade());
		employment.setPositionId(fullEmployment.positionId());
		employment.setStartDate(fullEmployment.startDate());
		employment.setStopDate(fullEmployment.stopDate());
		employment.setSurname(fullEmployment.surname());
		employment.setUserId(fullEmployment.userId());
		
		if (municipality.isCapitalizePosition()) {
			employment.setPositionName(StringUtils.capitalize(fullEmployment.positionName()));
		}
		else {
			employment.setPositionName(fullEmployment.positionName());
		}
		
		// if workHours is >= 100, it is likely in percentage, and then we normalize
		if (fullEmployment.WorkingHoursDenominator() != null && fullEmployment.workingHoursNumerator() != null && fullEmployment.WorkingHoursDenominator() >= 100) {
			employment.setWorkingHoursNumerator(37 * fullEmployment.workingHoursNumerator() / fullEmployment.WorkingHoursDenominator());
			employment.setWorkingHoursDenominator(37.00);
		}
		else {
			employment.setWorkingHoursNumerator(fullEmployment.workingHoursNumerator());
			employment.setWorkingHoursDenominator(fullEmployment.WorkingHoursDenominator());
		}

		employment.setLastUpdated(LocalDateTime.now());

		return employment;
	}
}

package dk.digitalidentity.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import dk.digitalidentity.dao.employment.Employment;
import dk.digitalidentity.dao.employment.EmploymentService;
import dk.digitalidentity.dao.municipality.Municipality;
import dk.digitalidentity.dao.municipality.MunicipalityService;
import dk.digitalidentity.integration.opus.MedarbejderService;
import dk.digitalidentity.integration.sofd.SofdCoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpusSyncService {
	private final MedarbejderService medarbejderService;
	private final MunicipalityService municipalityService;
	private final SofdCoreService sofdCoreService;
	private final EmploymentService employmentService;

	private Map<String, LocalDateTime> lastSyncMap = new HashMap<>();
	private Map<String, Boolean> fullSyncRunningMap = new HashMap<>();
	
	public void fullSync() {
		for (Municipality municipality : municipalityService.getAll()) {
			if (!municipality.isActive()) {
				log.warn(municipality.getName() + " : disabled");
				continue;
			}

			Boolean running = fullSyncRunningMap.get(municipality.getCvr());
			if (running != null && running == true) {
				log.warn(municipality.getName() + " : skipping fullSync - another full sync is already running");
				continue;
			}

			try {
				fullSyncRunningMap.put(municipality.getCvr(), true);
				lastSyncMap.put(municipality.getCvr(), LocalDateTime.now());

				long maxEmployeeId = medarbejderService.fullSync(municipality);
				if (maxEmployeeId <= 0) {
					log.error(municipality.getName() + " : full sync from OPUS failed, skipping update of OS2sofd");
					continue;
				}
				
				// find nearest 2000 value and potentially update how far we look for changes in OPUS for municipality
				maxEmployeeId /= 2000;
				maxEmployeeId += 1;
				maxEmployeeId *= 2000;
				if (maxEmployeeId > municipality.getUpperThreshold()) {
					log.info(municipality.getName() + " : updating upper threshold to " + maxEmployeeId);
					municipality.setUpperThreshold(maxEmployeeId);
					municipality = municipalityService.save(municipality);
				}

				sofdCoreService.fullSync(municipality, employmentService.getByCvr(municipality.getCvr()));
			}
			catch (Exception ex) {
				log.error(municipality.getName() + " : full sync failed", ex);
			}
			finally {
				fullSyncRunningMap.put(municipality.getCvr(), false);
			}
		}
	}
	
	public void deltaSync() {
		for (Municipality municipality : municipalityService.getAll()) {
			if (!municipality.isActive()) {
				continue;
			}

			Boolean running = fullSyncRunningMap.get(municipality.getCvr());
			if (running != null && running == true) {
				log.warn(municipality.getName() + " : skipping deltaSync - full sync is still running");
				continue;
			}

			try {
				LocalDateTime lastSync = lastSyncMap.get(municipality.getCvr());
				lastSyncMap.put(municipality.getCvr(), LocalDateTime.now());
	
				if (lastSync == null) {
					fullSyncRunningMap.put(municipality.getCvr(), true);
					medarbejderService.fullSync(municipality);
					sofdCoreService.fullSync(municipality, employmentService.getByCvr(municipality.getCvr()));
				}
				else {
					List<Employment> employments = medarbejderService.deltaSync(municipality, lastSync);
					if (employments != null && employments.size() > 0) {
						sofdCoreService.deltaSync(municipality, employments);
					}
				}
			}
			catch (Exception ex) {
				log.error(municipality.getName() + " : sync failed", ex);
			}
			finally {
				// we might flag it as running inside the job
				fullSyncRunningMap.put(municipality.getCvr(), false);
			}
		}
	}
}

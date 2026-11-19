package dk.digitalidentity.task;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dk.digitalidentity.dao.employment.EmploymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class CleanupJob {
	private final EmploymentService employmentService;

	// every day at 10:30, we remove any ancient Employments
	@Scheduled(cron = "0 30 10 * * ?")
	public void cleanup() {
		log.info("Running cleanup");

		try {
			employmentService.cleanup();

			log.info("Completed cleanup");
		}
		catch (Exception ex) {
			log.error("Error in cleanup job", ex);
		}
	}
}

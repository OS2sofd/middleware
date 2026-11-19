package dk.digitalidentity.task;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dk.digitalidentity.service.OpusSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class SyncJob {
	private final OpusSyncService opusSyncService;

	// 04:15 in the morning seems like a fine time to do a full sync
	@Scheduled(cron = "${cron.full:0 15 4 * * ?}")
	public void fullSync() {
		log.info("Running full sync");

		opusSyncService.fullSync();

		log.info("Completed full sync job");
	}
	
	// between 08:00 and 18:00 we will do delta at a bi-hourly basis
	@Scheduled(cron = "${cron.delta:0 15 8-18/2 * * ?}")
	public void deltaSync() {
		log.info("Running delta sync");

		opusSyncService.deltaSync();

		log.info("Completed delta sync job");
	}
}

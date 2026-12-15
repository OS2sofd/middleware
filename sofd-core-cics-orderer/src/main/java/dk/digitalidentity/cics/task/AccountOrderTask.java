package dk.digitalidentity.cics.task;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dk.digitalidentity.cics.service.AccountOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Component
@Slf4j
public class AccountOrderTask {
    private final AccountOrderService accountOrderService;

    @Scheduled(cron = "${cics.accountOrderer.cron:0 1/10 * * * *}")
    private void executeTask() {
        log.info("Running account order task");

        accountOrderService.executeTask();

        log.info("Finished account order task");
    }
}

package com.company.andy.feature.equipment.scheduling;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// ScheduledJob is run by Scheduler.

@Slf4j
@Component
@RequiredArgsConstructor
public class MaintenanceReminderRunner {

    public void run() {
        log.info("MaintenanceReminderScheduledJob started.");

        //do something

        log.info("MaintenanceReminderScheduledJob ended.");
    }
}

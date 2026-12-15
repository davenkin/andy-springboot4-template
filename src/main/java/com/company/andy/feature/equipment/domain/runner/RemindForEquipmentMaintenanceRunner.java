package com.company.andy.feature.equipment.domain.runner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// ScheduledService is run by Scheduler.

@Slf4j
@Component
@RequiredArgsConstructor
public class RemindForEquipmentMaintenanceRunner {

    public void run() {
        log.info("RemindForEquipmentMaintenanceRunner started.");

        //do something

        log.info("RemindForEquipmentMaintenanceRunner ended.");
    }
}

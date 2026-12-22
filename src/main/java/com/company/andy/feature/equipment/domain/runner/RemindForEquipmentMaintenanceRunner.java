package com.company.andy.feature.equipment.domain.runner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// Runners are background operations which operate on single or multiple objects.
// Runners can use either Repository or MongoTemplate to access database.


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

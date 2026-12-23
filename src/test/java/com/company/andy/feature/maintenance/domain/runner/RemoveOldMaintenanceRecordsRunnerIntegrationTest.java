package com.company.andy.feature.maintenance.domain.runner;

import com.company.andy.IntegrationTest;
import com.company.andy.common.model.AggregateRoot;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.equipment.api.org.command.EquipmentCommandService;
import com.company.andy.feature.maintenance.api.org.command.CreateMaintenanceRecordCommand;
import com.company.andy.feature.maintenance.api.org.command.MaintenanceRecordCommandService;
import com.company.andy.feature.maintenance.domain.MaintenanceRecord;
import com.company.andy.feature.maintenance.domain.MaintenanceRecordRepository;
import com.company.andy.feature.maintenance.domain.runner.RemoveOldMaintenanceRecordsRunner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.Instant;

import static com.company.andy.common.utils.Constants.MONGO_ID;
import static com.company.andy.feature.equipment.EquipmentTestFixture.randomCreateEquipmentCommand;
import static com.company.andy.feature.maintenance.MaintenanceRecordTestFixture.randomCreateMaintenanceRecordCommand;
import static java.time.temporal.ChronoUnit.DAYS;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.data.mongodb.core.query.Criteria.where;

class RemoveOldMaintenanceRecordsRunnerIntegrationTest extends IntegrationTest {
    @Autowired
    private MaintenanceRecordCommandService maintenanceRecordCommandService;

    @Autowired
    private EquipmentCommandService equipmentCommandService;

    @Autowired
    private RemoveOldMaintenanceRecordsRunner removeOldMaintenanceRecordsRunner;

    @Autowired
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Test
    void should_remove_old_maintenance_records() {
        // Prepare
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor);
        CreateMaintenanceRecordCommand createMaintenanceRecordCommand = randomCreateMaintenanceRecordCommand(equipmentId);
        String maintenanceRecordId = maintenanceRecordCommandService.createMaintenanceRecord(createMaintenanceRecordCommand, orgActor);
        String oldMaintenanceRecordId = maintenanceRecordCommandService.createMaintenanceRecord(createMaintenanceRecordCommand, orgActor);

        Query query = Query.query(where(MONGO_ID).is(oldMaintenanceRecordId));
        Update update = new Update().set(AggregateRoot.Fields.createdAt, Instant.now().minus(500, DAYS));
        mongoTemplate.updateFirst(query, update, MaintenanceRecord.class);

        // Execute
        removeOldMaintenanceRecordsRunner.run();

        // Verify
        assertFalse(maintenanceRecordRepository.exists(oldMaintenanceRecordId));
        assertTrue(maintenanceRecordRepository.exists(maintenanceRecordId));
    }
}

package com.company.andy.feature.maintenance.domain;

import com.company.andy.feature.equipment.domain.Equipment;
import org.junit.jupiter.api.Test;

import static com.company.andy.TestFixture.randomDescription;
import static com.company.andy.TestFixture.randomOrgId;
import static com.company.andy.feature.equipment.EquipmentTestFixture.randomEquipmentName;
import static com.company.andy.feature.equipment.EquipmentTestFixture.randomEquipmentStatus;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MaintenanceRecordTest {

    @Test
    void should_create_maintenance_record() {
        Equipment equipment = new Equipment(randomEquipmentName(), randomOrgId());

        MaintenanceRecord maintenanceRecord = new MaintenanceRecord(equipment,
                randomEquipmentStatus(),
                randomDescription(),
                "some-channel-record-id");

        assertNotNull(maintenanceRecord.getId());
    }
}

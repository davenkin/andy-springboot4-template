package com.company.andy.feature.equipment.eventhandler.external;

import com.company.andy.IntegrationTest;
import com.company.andy.feature.equipment.domain.Equipment;
import com.company.andy.feature.equipment.domain.EquipmentEngine;
import com.company.andy.feature.equipment.domain.EquipmentRepository;
import com.company.andy.feature.organization.domain.Organization;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static com.company.andy.feature.equipment.EquipmentTestFixture.randomEquipmentName;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExternalEquipmentInstalledEventHandlerTest extends IntegrationTest {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    void should_create_equipment_for_external_equipment_installed_event() {
        // Prepare
        ExternalEquipmentInstalledEvent event = ExternalEquipmentInstalledEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .equipmentId(UUID.randomUUID().toString())
                .orgId(Organization.newOrganizationId())
                .name(randomEquipmentName())
                .engine(new EquipmentEngine("Super model"))
                .build();

        // Execute
        eventConsumer.consumeExternalEvent(event);

        // Verify
        Equipment equipment = equipmentRepository.byId(event.getEquipmentId());
        assertEquals(event.getName(), equipment.getName());
    }
}

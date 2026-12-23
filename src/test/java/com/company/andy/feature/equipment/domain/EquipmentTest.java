package com.company.andy.feature.equipment.domain;

import com.company.andy.feature.organization.domain.Organization;
import org.junit.jupiter.api.Test;

import static com.company.andy.common.event.DomainEventType.EQUIPMENT_CREATED_EVENT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentTest {
    @Test
    void should_create_equipment() {
        Equipment equipment = new Equipment("name", Organization.newOrganizationId());
        assertEquals("name", equipment.getName());
        assertEquals(1, equipment.getDomainEvents().size());
        assertTrue(equipment.getDomainEvents().stream()
                .anyMatch(domainEvent -> domainEvent.getType() == EQUIPMENT_CREATED_EVENT));
    }
}

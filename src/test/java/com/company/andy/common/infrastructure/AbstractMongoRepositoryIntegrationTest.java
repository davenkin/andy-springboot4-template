package com.company.andy.common.infrastructure;

import com.company.andy.IntegrationTest;
import com.company.andy.common.exception.ServiceException;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.equipment.domain.Equipment;
import com.company.andy.feature.equipment.domain.EquipmentFactory;
import com.company.andy.feature.equipment.domain.EquipmentRepository;
import com.company.andy.feature.equipment.domain.event.EquipmentCreatedEvent;
import com.company.andy.feature.equipment.domain.event.EquipmentDeletedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static com.company.andy.common.event.DomainEventType.EQUIPMENT_CREATED_EVENT;
import static com.company.andy.common.event.DomainEventType.EQUIPMENT_DELETED_EVENT;
import static com.company.andy.common.exception.CommonErrorCode.NOT_FOUND;
import static com.company.andy.common.exception.CommonErrorCode.NOT_SAME_ORG;
import static com.company.andy.feature.equipment.EquipmentTestFixture.randomEquipmentName;
import static org.apache.commons.lang3.RandomStringUtils.secure;
import static org.junit.jupiter.api.Assertions.*;

class AbstractMongoRepositoryIntegrationTest extends IntegrationTest {

    @Autowired
    private EquipmentFactory equipmentFactory;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    void should_save_ar() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        Equipment equipment = equipmentFactory.create(randomEquipmentName(), orgActor.getOrgId());
        assertEquals(1, equipment.getDomainEvents().size());
        assertInstanceOf(EquipmentCreatedEvent.class, equipment.getDomainEvents().get(0));
        equipmentRepository.save(equipment);

        assertNull(equipment.getDomainEvents());

        EquipmentCreatedEvent createdEvent = latestDomainEventFor(equipment.getId(), EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);
        assertEquals(equipment.getId(), createdEvent.getEquipmentId());
        Equipment dbAr = equipmentRepository.byIdOptional(equipment.getId()).get();
        assertNull(dbAr.getDomainEvents());
    }

    @Test
    void should_save_ars() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        Equipment equipment1 = equipmentFactory.create(randomEquipmentName(), orgActor.getOrgId());
        Equipment equipment2 = equipmentFactory.create(randomEquipmentName(), orgActor.getOrgId());

        equipmentRepository.save(List.of(equipment1, equipment2));

        assertTrue(equipmentRepository.byIdOptional(equipment1.getId()).isPresent());
        assertTrue(equipmentRepository.byIdOptional(equipment2.getId()).isPresent());
        EquipmentCreatedEvent createdEvent1 = latestDomainEventFor(equipment1.getId(), EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);
        assertEquals(equipment1.getId(), createdEvent1.getArId());
        EquipmentCreatedEvent createdEvent2 = latestDomainEventFor(equipment2.getId(), EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);
        assertEquals(equipment2.getId(), createdEvent2.getEquipmentId());
    }

    @Test
    void should_throw_exception_if_ars_are_not_the_same_org() {
        Equipment equipment1 = equipmentFactory.create(randomEquipmentName(), createTestingOrgAndMember().toOrgActor().getOrgId());
        Equipment equipment2 = equipmentFactory.create(randomEquipmentName(), createTestingOrgAndMember().toOrgActor().getOrgId());

        ServiceException exception = assertThrows(ServiceException.class, () -> equipmentRepository.save(List.of(equipment1, equipment2)));
        assertEquals(NOT_SAME_ORG, exception.getCode());
    }

    @Test
    void should_delete_ar() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        Equipment equipment = equipmentFactory.create(randomEquipmentName(), orgActor.getOrgId());
        equipmentRepository.save(equipment);

        Equipment createdEquipment = equipmentRepository.byIdOptional(equipment.getId()).get();
        createdEquipment.onDelete();
        equipmentRepository.delete(createdEquipment);

        assertNull(equipment.getDomainEvents());
        assertFalse(equipmentRepository.byIdOptional(equipment.getId()).isPresent());
        EquipmentDeletedEvent deletedEvent = latestDomainEventFor(equipment.getId(), EQUIPMENT_DELETED_EVENT, EquipmentDeletedEvent.class);
        assertEquals(equipment.getId(), deletedEvent.getEquipmentId());
    }

    @Test
    void should_delete_ars() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        Equipment equipment1 = equipmentFactory.create(randomEquipmentName(), orgActor.getOrgId());
        Equipment equipment2 = equipmentFactory.create(randomEquipmentName(), orgActor.getOrgId());
        equipmentRepository.save(List.of(equipment1, equipment2));

        Equipment createdEquipment1 = equipmentRepository.byIdOptional(equipment1.getId()).get();
        Equipment createdEquipment2 = equipmentRepository.byIdOptional(equipment2.getId()).get();
        createdEquipment1.onDelete();
        createdEquipment2.onDelete();
        equipmentRepository.delete(List.of(createdEquipment1, createdEquipment2));

        assertNull(equipment1.getDomainEvents());
        assertNull(equipment2.getDomainEvents());
        assertFalse(equipmentRepository.byIdOptional(equipment1.getId()).isPresent());
        assertFalse(equipmentRepository.byIdOptional(equipment2.getId()).isPresent());

        EquipmentDeletedEvent deletedEvent1 = latestDomainEventFor(equipment1.getId(), EQUIPMENT_DELETED_EVENT, EquipmentDeletedEvent.class);
        assertEquals(equipment1.getId(), deletedEvent1.getEquipmentId());
        EquipmentDeletedEvent deletedEvent2 = latestDomainEventFor(equipment2.getId(), EQUIPMENT_DELETED_EVENT, EquipmentDeletedEvent.class);
        assertEquals(equipment2.getId(), deletedEvent2.getEquipmentId());
    }

    @Test
    void should_throw_exception_if_not_the_same_org_for_delete() {
        Equipment equipment1 = equipmentFactory.create(randomEquipmentName(), createTestingOrgAndMember().toOrgActor().getOrgId());
        Equipment equipment2 = equipmentFactory.create(randomEquipmentName(), createTestingOrgAndMember().toOrgActor().getOrgId());

        ServiceException exception = assertThrows(ServiceException.class, () -> equipmentRepository.delete(List.of(equipment1, equipment2)));
        assertEquals(NOT_SAME_ORG, exception.getCode());
    }

    @Test
    void should_fetch_ar_by_id() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        Equipment equipment = equipmentFactory.create(randomEquipmentName(), orgActor.getOrgId());
        assertFalse(equipmentRepository.exists(equipment.getId(), orgActor.getOrgId()));

        equipmentRepository.save(equipment);

        assertEquals(equipment.getId(), equipmentRepository.byId(equipment.getId()).getId());
        assertEquals(equipment.getId(), equipmentRepository.byId(equipment.getId(), orgActor.getOrgId()).getId());
        assertEquals(equipment.getId(), equipmentRepository.byIdOptional(equipment.getId(), orgActor.getOrgId()).get().getId());
        assertEquals(equipment.getId(), equipmentRepository.byIdOptional(equipment.getId()).get().getId());
        assertTrue(equipmentRepository.exists(equipment.getId(), orgActor.getOrgId()));

        assertEquals(NOT_FOUND, assertThrows(ServiceException.class,
                () -> equipmentRepository.byId(secure().nextAlphanumeric(5), secure().nextAlphanumeric(5))).getCode());
        assertEquals(NOT_FOUND,
                assertThrows(ServiceException.class, () -> equipmentRepository.byId(secure().nextAlphanumeric(5))).getCode());

        assertFalse(equipmentRepository.byIdOptional(secure().nextAlphanumeric(5)).isPresent());
        assertFalse(equipmentRepository.byIdOptional(secure().nextAlphanumeric(5), secure().nextAlphanumeric(5)).isPresent());
    }
}
package com.company.andy.common.event.consume;

import com.company.andy.IntegrationTest;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.equipment.command.EquipmentCommandService;
import com.company.andy.feature.equipment.domain.EquipmentRepository;
import com.company.andy.feature.equipment.domain.event.EquipmentCreatedEvent;
import com.company.andy.feature.equipment.domain.event.EquipmentHolderUpdatedEvent;
import com.company.andy.feature.equipment.domain.event.EquipmentNameUpdatedEvent;
import com.company.andy.feature.equipment.domain.event.EquipmentStatusUpdatedEvent;
import com.company.andy.feature.maintenance.command.CreateMaintenanceRecordCommand;
import com.company.andy.feature.maintenance.command.MaintenanceRecordCommandService;
import com.company.andy.feature.maintenance.domain.event.MaintenanceRecordCreatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

import static com.company.andy.TestFixture.randomMemberActor;
import static com.company.andy.common.event.DomainEventType.*;
import static com.company.andy.feature.equipment.EquipmentTestFixture.*;
import static com.company.andy.feature.maintenance.MaintenanceRecordTestFixture.randomCreateMaintenanceRecordCommand;
import static org.junit.jupiter.api.Assertions.*;

class EventConsumerIntegrationTest extends IntegrationTest {

    @Autowired
    private EquipmentCommandService equipmentCommandService;

    @Autowired
    private ConsumingEventDao consumingEventDao;

    @Autowired
    private TestingEquipmentCreatedEventHandler testingEquipmentCreatedEventHandler;

    @Autowired
    private TestingIdempotentEquipmentCreatedEventHandler testingIdempotentEquipmentCreatedEventHandler;

    @Autowired
    private TestingUrgentEquipmentCreatedEventHandler testingUrgentEquipmentCreatedEventHandler;

    @Autowired
    private TestingEquipmentUpdatedEventHandler testingEquipmentUpdatedEventHandler;

    @Autowired
    private TestingEquipmentNameUpdatedEventHandler testingEquipmentNameUpdatedEventHandler;

    @Autowired
    private TestingEquipmentStatusUpdatedEventHandler testingEquipmentStatusUpdatedEventHandler;

    @Autowired
    private TestingEquipmentHolderUpdatedEventHandler testingEquipmentHolderUpdatedEventHandler;

    @Autowired
    private TestingErrorNonTxEquipmentHolderUpdatedEventHandler testingErrorNonTxEquipmentHolderUpdatedEventHandler;

    @Autowired
    private TestingErrorTxEquipmentHolderUpdatedEventHandler testingErrorTxEquipmentHolderUpdatedEventHandler;

    @Autowired
    private MaintenanceRecordCommandService maintenanceRecordCommandService;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    void handlers_should_only_handle_events_that_they_can_handle() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        EquipmentCreatedEvent createdEvent = latestDomainEventFor(equipmentId, EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);

        eventConsumer.consumeDomainEvent(createdEvent);

        assertEquals(1,
                testingEquipmentCreatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(createdEvent.getId())).count());
        assertEquals(0,
                testingEquipmentStatusUpdatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(createdEvent.getId()))
                        .count());
        assertTrue(consumingEventDao.exists(createdEvent.getId(), testingEquipmentCreatedEventHandler));
    }

    @Test
    void should_call_handlers_for_event_hierarchy() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        equipmentCommandService.updateEquipmentName(equipmentId, randomUpdateEquipmentNameCommand(), orgActor.getOrgId());
        EquipmentNameUpdatedEvent updatedEvent = latestDomainEventFor(equipmentId, EQUIPMENT_NAME_UPDATED_EVENT, EquipmentNameUpdatedEvent.class);

        eventConsumer.consumeDomainEvent(updatedEvent);

        assertEquals(1,
                testingEquipmentUpdatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(updatedEvent.getId())).count());
        assertEquals(1,
                testingEquipmentNameUpdatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(updatedEvent.getId()))
                        .count());
        assertTrue(consumingEventDao.exists(updatedEvent.getId(), testingEquipmentUpdatedEventHandler));
        assertTrue(consumingEventDao.exists(updatedEvent.getId(), testingEquipmentNameUpdatedEventHandler));
    }

    @Test
    void multiple_handlers_should_run_in_order_of_priority() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        EquipmentCreatedEvent createdEvent = latestDomainEventFor(equipmentId, EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);

        eventConsumer.consumeDomainEvent(createdEvent);

        Instant urgentHandledAt = testingUrgentEquipmentCreatedEventHandler.getHandledEvents().stream()
                .filter(it -> it.event().getId().equals(createdEvent.getId())).findFirst().get().handledAt();
        Instant secondHandledAt = testingEquipmentCreatedEventHandler.getHandledEvents().stream()
                .filter(it -> it.event().getId().equals(createdEvent.getId())).findFirst().get().handledAt();
        Instant thirdHandledAt = testingIdempotentEquipmentCreatedEventHandler.getHandledEvents().stream()
                .filter(it -> it.event().getId().equals(createdEvent.getId())).findFirst().get().handledAt();
        assertTrue(urgentHandledAt.isBefore(secondHandledAt));
        assertTrue(secondHandledAt.isBefore(thirdHandledAt));
    }

    @Test
    void should_record_consumed_status_for_handlers() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        equipmentCommandService.updateEquipmentHolder(equipmentId, randomUpdateEquipmentHolderCommand(), orgActor.getOrgId());
        EquipmentHolderUpdatedEvent holderUpdatedEvent = latestDomainEventFor(equipmentId, EQUIPMENT_HOLDER_UPDATED_EVENT,
                EquipmentHolderUpdatedEvent.class);

        assertThrows(RuntimeException.class, () -> eventConsumer.consumeDomainEvent(holderUpdatedEvent));

        assertTrue(consumingEventDao.exists(holderUpdatedEvent.getId(), testingErrorNonTxEquipmentHolderUpdatedEventHandler));
        assertFalse(consumingEventDao.exists(holderUpdatedEvent.getId(), testingErrorTxEquipmentHolderUpdatedEventHandler));
    }

    @Test
    void should_not_mark_as_consumed_for_idempotent_handler() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        EquipmentCreatedEvent createdEvent = latestDomainEventFor(equipmentId, EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);

        eventConsumer.consumeDomainEvent(createdEvent);

        assertTrue(consumingEventDao.exists(createdEvent.getId(), testingEquipmentCreatedEventHandler));
        assertFalse(consumingEventDao.exists(createdEvent.getId(), testingIdempotentEquipmentCreatedEventHandler));
    }

    @Test
    void multiple_handlers_should_run_independently() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        equipmentCommandService.updateEquipmentHolder(equipmentId, randomUpdateEquipmentHolderCommand(), orgActor.getOrgId());
        EquipmentHolderUpdatedEvent holderUpdatedEvent = latestDomainEventFor(equipmentId, EQUIPMENT_HOLDER_UPDATED_EVENT,
                EquipmentHolderUpdatedEvent.class);

        assertThrows(RuntimeException.class, () -> eventConsumer.consumeDomainEvent(holderUpdatedEvent));

        assertEquals(1,
                testingEquipmentHolderUpdatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(holderUpdatedEvent.getId()))
                        .count());
        assertEquals(1, testingErrorNonTxEquipmentHolderUpdatedEventHandler.getHandledEvents().stream()
                .filter(it -> it.event().getId().equals(holderUpdatedEvent.getId())).count());
        assertEquals(1, testingErrorTxEquipmentHolderUpdatedEventHandler.getHandledEvents().stream()
                .filter(it -> it.event().getId().equals(holderUpdatedEvent.getId())).count());
    }

    @Test
    void should_not_run_handle_duplicated_event_for_non_idempotent_handler() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        EquipmentCreatedEvent createdEvent = latestDomainEventFor(equipmentId, EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);

        eventConsumer.consumeDomainEvent(createdEvent);
        assertEquals(1,
                testingEquipmentCreatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(createdEvent.getId())).count());

        // consume again
        eventConsumer.consumeDomainEvent(createdEvent);
        assertEquals(1,
                testingEquipmentCreatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(createdEvent.getId())).count());
    }

    @Test
    void should_run_handle_duplicated_event_for_idempotent_handler() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        EquipmentCreatedEvent createdEvent = latestDomainEventFor(equipmentId, EQUIPMENT_CREATED_EVENT, EquipmentCreatedEvent.class);

        eventConsumer.consumeDomainEvent(createdEvent);
        assertEquals(1,
                testingIdempotentEquipmentCreatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(createdEvent.getId()))
                        .count());

        // consume again
        eventConsumer.consumeDomainEvent(createdEvent);
        assertEquals(2,
                testingIdempotentEquipmentCreatedEventHandler.getHandledEvents().stream().filter(it -> it.event().getId().equals(createdEvent.getId()))
                        .count());
    }

    @Test
    void event_handler_can_further_raise_events_and_been_handled() {
        OrgActor orgActor = randomMemberActor();
        String equipmentId = equipmentCommandService.createEquipment(randomCreateEquipmentCommand(), orgActor.getOrgId(), orgActor);
        assertNull(equipmentRepository.byId(equipmentId).getStatus());

        CreateMaintenanceRecordCommand createMaintenanceRecordCommand = randomCreateMaintenanceRecordCommand(equipmentId);
        String maintenanceRecordId = maintenanceRecordCommandService.createMaintenanceRecord(createMaintenanceRecordCommand, orgActor.getOrgId());
        MaintenanceRecordCreatedEvent maintenanceRecordCreatedEvent = latestDomainEventFor(maintenanceRecordId, MAINTENANCE_RECORD_CREATED_EVENT,
                MaintenanceRecordCreatedEvent.class);
        eventConsumer.consumeDomainEvent(maintenanceRecordCreatedEvent);

        assertEquals(createMaintenanceRecordCommand.status(), equipmentRepository.byId(equipmentId).getStatus());
        assertNotNull(latestDomainEventFor(equipmentId, EQUIPMENT_STATUS_UPDATED_EVENT, EquipmentStatusUpdatedEvent.class));
    }
}
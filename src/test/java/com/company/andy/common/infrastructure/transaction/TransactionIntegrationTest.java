package com.company.andy.common.infrastructure.transaction;

import com.company.andy.IntegrationTest;
import com.company.andy.common.exception.ServiceException;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.equipment.api.org.command.CreateEquipmentCommand;
import com.company.andy.feature.equipment.api.org.command.EquipmentCommandService;
import com.company.andy.feature.equipment.api.org.command.UpdateEquipmentHolderCommand;
import com.company.andy.feature.equipment.api.org.command.UpdateEquipmentNameCommand;
import com.company.andy.feature.equipment.domain.Equipment;
import com.company.andy.feature.equipment.domain.EquipmentRepository;
import com.company.andy.feature.equipment.domain.event.EquipmentNameUpdatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.company.andy.common.event.DomainEventType.EQUIPMENT_NAME_UPDATED_EVENT;
import static com.company.andy.feature.equipment.EquipmentTestFixture.*;
import static org.junit.jupiter.api.Assertions.*;

class TransactionIntegrationTest extends IntegrationTest {

    @Autowired
    protected TestingTransactionService testingTransactionService;
    @Autowired
    private EquipmentRepository equipmentRepository;
    @Autowired
    private EquipmentCommandService equipmentCommandService;

    @Test
    void transaction_should_cover_both_aggregate_root_and_domain_event() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        CreateEquipmentCommand createEquipmentCommand = randomCreateEquipmentCommand();
        CreateEquipmentCommand createAnotherEquipmentCommand = randomCreateEquipmentCommand();
        String equipmentId = equipmentCommandService.createEquipment(createEquipmentCommand, orgActor);
        equipmentCommandService.createEquipment(createAnotherEquipmentCommand, orgActor);

        UpdateEquipmentNameCommand updateEquipmentNameCommand = new UpdateEquipmentNameCommand(createAnotherEquipmentCommand.name());
        assertThrows(ServiceException.class,
                () -> equipmentCommandService.updateEquipmentName(equipmentId, updateEquipmentNameCommand, orgActor));

        assertEquals(createEquipmentCommand.name(), equipmentRepository.byId(equipmentId).getName());
        assertNull(latestDomainEventFor(equipmentId, EQUIPMENT_NAME_UPDATED_EVENT, EquipmentNameUpdatedEvent.class));
    }

    @Test
    void should_rollback_for_exception_thrown_within_same_transaction() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        CreateEquipmentCommand createEquipmentCommand = randomCreateEquipmentCommand();
        String equipmentId = equipmentCommandService.createEquipment(createEquipmentCommand, orgActor);
        UpdateEquipmentNameCommand updateEquipmentNameCommand = randomUpdateEquipmentNameCommand();
        UpdateEquipmentHolderCommand updateEquipmentHolderCommand = randomUpdateEquipmentHolderCommand();

        assertThrows(RuntimeException.class, () -> testingTransactionService.throwExceptionWithTransaction(equipmentId,
                updateEquipmentNameCommand,
                updateEquipmentHolderCommand, orgActor));

        Equipment dbEquipment = equipmentRepository.byId(equipmentId);
        assertNotEquals(updateEquipmentNameCommand.name(), dbEquipment.getName());
        assertNotEquals(updateEquipmentHolderCommand.name(), dbEquipment.getHolder());
        assertNull(latestDomainEventFor(equipmentId, EQUIPMENT_NAME_UPDATED_EVENT, EquipmentNameUpdatedEvent.class));
    }

    @Test
    void should_not_rollback_for_exception_thrown_without_transaction() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        CreateEquipmentCommand createEquipmentCommand = randomCreateEquipmentCommand();
        String equipmentId = equipmentCommandService.createEquipment(createEquipmentCommand, orgActor);
        UpdateEquipmentNameCommand updateEquipmentNameCommand = randomUpdateEquipmentNameCommand();
        UpdateEquipmentHolderCommand updateEquipmentHolderCommand = randomUpdateEquipmentHolderCommand();

        assertThrows(RuntimeException.class, () -> testingTransactionService.throwExceptionAtTheEndWithoutTransaction(equipmentId,
                updateEquipmentNameCommand,
                updateEquipmentHolderCommand,
                orgActor));

        Equipment dbEquipment = equipmentRepository.byId(equipmentId);
        assertEquals(updateEquipmentNameCommand.name(), dbEquipment.getName());
        assertEquals(updateEquipmentHolderCommand.name(), dbEquipment.getHolder());
        assertNotNull(latestDomainEventFor(equipmentId, EQUIPMENT_NAME_UPDATED_EVENT, EquipmentNameUpdatedEvent.class));
    }
}
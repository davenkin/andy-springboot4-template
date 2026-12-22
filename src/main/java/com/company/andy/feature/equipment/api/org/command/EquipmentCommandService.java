package com.company.andy.feature.equipment.api.org.command;

import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.equipment.domain.Equipment;
import com.company.andy.feature.equipment.domain.EquipmentFactory;
import com.company.andy.feature.equipment.domain.EquipmentRepository;
import com.company.andy.feature.equipment.domain.service.EquipmentDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// CommandService handles Command objects and orchestrates the processing flow.
// CommandService should not contain business logic but delegate to AggregateRoot or DomainService.
// CommandService represents the "C" in CQRS

@Slf4j
@Component
@RequiredArgsConstructor
public class EquipmentCommandService {
    private final EquipmentRepository equipmentRepository;
    private final EquipmentFactory equipmentFactory;
    private final EquipmentDomainService equipmentDomainService;

    @Transactional
    public String createEquipment(CreateEquipmentCommand command, OrgActor orgActor) {
        Equipment equipment = equipmentFactory.create(command.name(), orgActor.getOrgId());
        equipmentRepository.save(equipment);
        log.info("Created Equipment[{}].", equipment.getId());
        return equipment.getId();
    }

    // Demonstrates how to use DomainService
    @Transactional
    public void updateEquipmentName(String equipmentId, UpdateEquipmentNameCommand command, OrgActor orgActor) {
        Equipment equipment = equipmentRepository.byId(equipmentId, orgActor.getOrgId());
        equipmentDomainService.updateEquipmentName(equipment, command.name());
        equipmentRepository.save(equipment);
        log.info("Updated name for Equipment[{}].", equipment.getId());
    }

    @Transactional
    public void updateEquipmentHolder(String equipmentId, UpdateEquipmentHolderCommand command, OrgActor orgActor) {
        Equipment equipment = equipmentRepository.byId(equipmentId, orgActor.getOrgId());
        equipment.updateHolder(command.name());
        equipmentRepository.save(equipment);
        log.info("Updated holder for Equipment[{}].", equipment.getId());
    }

    @Transactional
    public void deleteEquipment(String equipmentId, OrgActor orgActor) {
        Equipment equipment = equipmentRepository.byId(equipmentId, orgActor.getOrgId());
        equipment.onDelete();
        equipmentRepository.delete(equipment);
        log.info("Deleted Equipment[{}].", equipmentId);
    }
}

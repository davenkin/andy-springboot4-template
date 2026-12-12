package com.company.andy.feature.equipment.api.org;

import com.company.andy.common.configuration.profile.EnableOnlyForLocal;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.common.utils.PagedResponse;
import com.company.andy.common.utils.ResponseId;
import com.company.andy.feature.equipment.api.org.command.CreateEquipmentCommand;
import com.company.andy.feature.equipment.api.org.command.EquipmentCommandService;
import com.company.andy.feature.equipment.api.org.command.UpdateEquipmentHolderCommand;
import com.company.andy.feature.equipment.api.org.command.UpdateEquipmentNameCommand;
import com.company.andy.feature.equipment.api.org.query.EquipmentQueryService;
import com.company.andy.feature.equipment.api.org.query.PageEquipmentsQuery;
import com.company.andy.feature.equipment.api.org.query.QDetailedEquipment;
import com.company.andy.feature.equipment.api.org.query.QPagedEquipment;
import com.company.andy.feature.equipment.domain.EquipmentSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;

// Controller should be thin and calls into CommandService and QueryService.

@EnableOnlyForLocal
@Tag(name = "EquipmentController", description = "Equipment management APIs")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/equipments")
public class EquipmentController {
    private final EquipmentCommandService equipmentCommandService;
    private final EquipmentQueryService equipmentQueryService;

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Create an equipment")
    public ResponseId createEquipment(@RequestBody @Valid CreateEquipmentCommand command,
                                      @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        return new ResponseId(this.equipmentCommandService.createEquipment(command, orgActor));
    }

    @Operation(summary = "Update an equipment's name")
    @PutMapping("/{id}/name")
    public void updateEquipmentName(
            @PathVariable("id") @NotBlank
            @Parameter(description = "Id of the equipment")
            String equipmentId,
            @RequestBody @Valid UpdateEquipmentNameCommand command,
            @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        this.equipmentCommandService.updateEquipmentName(equipmentId, command, orgActor);
    }

    @Operation(summary = "Update an equipment's holder")
    @PutMapping("/{id}/holder")
    public void updateEquipmentHolder(
            @PathVariable("id") @NotBlank String equipmentId,
            @RequestBody @Valid UpdateEquipmentHolderCommand command,
            @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        this.equipmentCommandService.updateEquipmentHolder(equipmentId, command, orgActor);
    }

    @Operation(summary = "Delete an equipment")
    @DeleteMapping("/{id}")
    public void deleteEquipment(@PathVariable("id") @NotBlank String equipmentId,
                                @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        this.equipmentCommandService.deleteEquipment(equipmentId, orgActor);
    }

    @Operation(summary = "Query equipments with pagination")
    @PostMapping("/paged")
    public PagedResponse<QPagedEquipment> pageEquipments(
            @RequestBody @Valid PageEquipmentsQuery query,
            @AuthenticationPrincipal @NotNull OrgActor actor) {
        return this.equipmentQueryService.pageEquipments(query, actor.getOrgId());
    }

    @Operation(summary = "Get an equipment's detail")
    @GetMapping("/{id}")
    public QDetailedEquipment getEquipmentDetail(
            @PathVariable("id") @NotBlank String equipmentId,
            @AuthenticationPrincipal @NotNull OrgActor actor) {
        return this.equipmentQueryService.getEquipmentDetail(equipmentId, actor.getOrgId());
    }

    @Operation(summary = "Get all equipment summaries for an organization")
    @GetMapping("/summaries")
    public List<EquipmentSummary> getAllEquipmentSummaries(@AuthenticationPrincipal @NotNull OrgActor actor) {
        return this.equipmentQueryService.getAllEquipmentSummaries(actor.getOrgId());
    }
}

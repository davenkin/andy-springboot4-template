package com.company.andy.feature.maintenance.api.org;

import com.company.andy.common.configuration.profile.EnableOnlyForLocal;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.common.utils.PagedResponse;
import com.company.andy.common.utils.ResponseId;
import com.company.andy.feature.maintenance.api.org.command.CreateMaintenanceRecordCommand;
import com.company.andy.feature.maintenance.api.org.command.MaintenanceRecordCommandService;
import com.company.andy.feature.maintenance.api.org.query.MaintenanceRecordQueryService;
import com.company.andy.feature.maintenance.api.org.query.PageMaintenanceRecordsQuery;
import com.company.andy.feature.maintenance.api.org.query.QDetailedMaintenanceRecord;
import com.company.andy.feature.maintenance.api.org.query.QPagedMaintenanceRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;

// Controllers should be thin and delegate to CommandService and QueryService.

@EnableOnlyForLocal
@Tag(name = "MaintenanceRecordController", description = "Equipments' maintenance record APIs")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/maintenance-records")
public class MaintenanceRecordController {
    private final MaintenanceRecordCommandService maintenanceRecordCommandService;
    private final MaintenanceRecordQueryService maintenanceRecordQueryService;

    @Operation(summary = "Create a maintenance record")
    @ResponseStatus(CREATED)
    @PostMapping
    public ResponseId createMaintenanceRecord(
            @RequestBody @Valid CreateMaintenanceRecordCommand command,
            @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        return new ResponseId(maintenanceRecordCommandService.createMaintenanceRecord(command, orgActor));
    }

    @Operation(summary = "Delete a maintenance record")
    @DeleteMapping("/{id}")
    public void deleteMaintenanceRecord(
            @PathVariable("id") @NotBlank String maintenanceRecordId,
            @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        this.maintenanceRecordCommandService.deleteMaintenanceRecord(maintenanceRecordId, orgActor);
    }

    @Operation(summary = "Query maintenance records with pagination")
    @PostMapping("/paged")
    public PagedResponse<QPagedMaintenanceRecord> pageMaintenanceRecords(
            @RequestBody @Valid PageMaintenanceRecordsQuery query,
            @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        return maintenanceRecordQueryService.pageMaintenanceRecords(query, orgActor);
    }

    @Operation(summary = "Get a maintenance record's detail")
    @GetMapping("/{id}")
    public QDetailedMaintenanceRecord getMaintenanceRecordDetail(
            @PathVariable("id") @NotBlank String maintenanceRecordId,
            @AuthenticationPrincipal @NotNull OrgActor orgActor) {
        return maintenanceRecordQueryService.getMaintenanceRecordDetail(maintenanceRecordId, orgActor);
    }
}

package com.company.andy.feature.equipment.eventhandler;

import com.company.andy.common.event.consume.AbstractEventHandler;
import com.company.andy.common.utils.SilentExecutor;
import com.company.andy.feature.equipment.domain.event.EquipmentDeletedEvent;
import com.company.andy.feature.maintenance.domain.runner.DeleteAllMaintenanceRecordsUnderEquipmentRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// Demonstrates deletion events which results in related resources to be cleaned up.
// After Equipment gets deleted, all MaintenanceRecords under it should also be deleted.

@Slf4j
@Component
@RequiredArgsConstructor
public class EquipmentDeletedEventEventHandler extends AbstractEventHandler<EquipmentDeletedEvent> {
    private final DeleteAllMaintenanceRecordsUnderEquipmentRunner deleteAllMaintenanceRecordsUnderEquipmentRunner;

    @Override
    public void handle(EquipmentDeletedEvent event) {
        SilentExecutor.execute(() -> deleteAllMaintenanceRecordsUnderEquipmentRunner.run(event.getEquipmentId()));
    }

    @Override
    public boolean isIdempotent() {
        // This handler can run multiple times safely
        return true;
    }

    @Override
    public boolean isTransactional() {
        // Not transactional as it deletes multiple records which can exceed Mongo's transaction restrictions
        return false;
    }
}

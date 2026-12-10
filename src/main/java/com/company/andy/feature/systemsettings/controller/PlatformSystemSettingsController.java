package com.company.andy.feature.systemsettings.controller;

import com.company.andy.common.configuration.profile.EnableOnlyForLocal;
import com.company.andy.common.model.actor.PlatformActor;
import com.company.andy.feature.systemsettings.command.SystemSettingsCommandService;
import com.company.andy.feature.systemsettings.command.UpdateSystemBaseSettingsCommand;
import com.company.andy.feature.systemsettings.query.QSystemSettings;
import com.company.andy.feature.systemsettings.query.SystemSettingsQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

// Controller should be thin and calls into CommandService and QueryService.
// Here PlatformSystemSettingsController belongs to the Platform API plane and should be prefixed with "Platform".

@EnableOnlyForLocal
@Tag(name = "PlatformSystemSettingsController", description = "System settings APIs for Platform API plane")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/platform/system-settings")
public class PlatformSystemSettingsController {
    private final SystemSettingsCommandService systemSettingsCommandService;
    private final SystemSettingsQueryService systemSettingsQueryService;

    @Operation(summary = "Get system settings")
    @GetMapping
    public QSystemSettings getSystemSettings(@AuthenticationPrincipal @NotNull PlatformActor platformActor) {
        return systemSettingsQueryService.getSystemSettings(platformActor);
    }

    @Operation(summary = "Update system base settings")
    @PutMapping("/base-settings")
    public void updateBaseSetting(@RequestBody @Valid UpdateSystemBaseSettingsCommand command, @AuthenticationPrincipal @NotNull PlatformActor platformActor) {
        systemSettingsCommandService.updateBaseSettings(command, platformActor);
    }
}

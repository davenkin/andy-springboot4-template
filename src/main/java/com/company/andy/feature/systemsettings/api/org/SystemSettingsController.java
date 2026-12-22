package com.company.andy.feature.systemsettings.api.org;

import com.company.andy.common.configuration.profile.EnableOnlyForLocal;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.systemsettings.api.org.query.QSystemSettings;
import com.company.andy.feature.systemsettings.api.org.query.SystemSettingsQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Controllers should be thin and delegate to CommandService and QueryService.

@EnableOnlyForLocal
@Tag(name = "SystemSettingsController", description = "System settings APIs")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/system-settings")
public class SystemSettingsController {
    private final SystemSettingsQueryService systemSettingsQueryService;

    @Operation(summary = "Get system settings")
    @GetMapping
    public QSystemSettings getSystemSettings(@AuthenticationPrincipal @NotNull OrgActor orgActor) {
        return systemSettingsQueryService.getSystemSettings(orgActor);
    }
}

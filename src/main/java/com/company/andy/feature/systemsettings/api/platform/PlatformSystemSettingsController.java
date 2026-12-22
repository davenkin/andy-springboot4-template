package com.company.andy.feature.systemsettings.api.platform;

import com.company.andy.common.configuration.profile.EnableOnlyForLocal;
import com.company.andy.common.model.actor.PlatformActor;
import com.company.andy.feature.systemsettings.api.platform.command.PlatformSystemSettingsCommandService;
import com.company.andy.feature.systemsettings.api.platform.command.PlatformUpdateSystemBaseSettingsCommand;
import com.company.andy.feature.systemsettings.api.platform.query.PlatformSystemSettingsQueryService;
import com.company.andy.feature.systemsettings.api.platform.query.QPlatformSystemSettings;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

// Controllers should be thin and delegate to CommandService and QueryService.
// Here PlatformSystemSettingsController belongs to the Platform API plane and should be prefixed with "Platform".

@EnableOnlyForLocal
@Tag(name = "PlatformSystemSettingsController", description = "System settings APIs for Platform API plane")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/platform/system-settings")
public class PlatformSystemSettingsController {
    private final PlatformSystemSettingsCommandService platformSystemSettingsCommandService;
    private final PlatformSystemSettingsQueryService platformSystemSettingsQueryService;

    @Operation(summary = "Get system settings")
    @GetMapping
    public QPlatformSystemSettings getSystemSettings(@AuthenticationPrincipal @NotNull PlatformActor platformActor) {
        return platformSystemSettingsQueryService.getSystemSettings(platformActor);
    }

    @Operation(summary = "Update system base settings")
    @PutMapping("/base-settings")
    public void updateBaseSetting(@RequestBody @Valid PlatformUpdateSystemBaseSettingsCommand command,
                                  @AuthenticationPrincipal @NotNull PlatformActor platformActor) {
        platformSystemSettingsCommandService.updateBaseSettings(command, platformActor);
    }
}

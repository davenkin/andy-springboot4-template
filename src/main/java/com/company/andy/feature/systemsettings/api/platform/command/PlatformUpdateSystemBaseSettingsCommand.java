package com.company.andy.feature.systemsettings.api.platform.command;

import com.company.andy.feature.systemsettings.domain.BaseSettings;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

// Command objects are the mutation data you send to the controller, which usually results in state changes in the system.
// Here PlatformUpdateSystemBaseSettingsCommand belongs to the Platform API plane and should be prefixed with "Platform".


@Builder
public record PlatformUpdateSystemBaseSettingsCommand(
        @Schema(description = "Base settings")
        @NotNull @Valid BaseSettings baseSettings) {
}

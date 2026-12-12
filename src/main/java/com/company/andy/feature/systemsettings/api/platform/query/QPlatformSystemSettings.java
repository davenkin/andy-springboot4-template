package com.company.andy.feature.systemsettings.api.platform.query;

import com.company.andy.feature.systemsettings.domain.BaseSettings;
import lombok.Builder;

// Here QPlatformSystemSettings belongs to the Platform API plane and should be prefixed with "QPlatform".

@Builder
public record QPlatformSystemSettings(
        BaseSettings baseSettings) {
}

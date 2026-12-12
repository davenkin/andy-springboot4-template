package com.company.andy.feature.systemsettings.api.platform.query;


// QueryService is used for querying data, which represent the "Q" of CQRS,
// QueryService can call repositories or directly use MongoTemplate to query database.
// Here PlatformSystemSettingsQueryService belongs to the Platform API plane and should be prefixed with "Platform".

import com.company.andy.common.model.actor.PlatformActor;
import com.company.andy.feature.systemsettings.domain.SystemSettings;
import com.company.andy.feature.systemsettings.domain.SystemSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static java.util.Objects.requireNonNull;

@Component
@RequiredArgsConstructor
public class PlatformSystemSettingsQueryService {
    private final SystemSettingsRepository systemSettingsRepository;

    public QPlatformSystemSettings getSystemSettings(PlatformActor platformActor) {
        requireNonNull(platformActor, "platformActor must not be null.");

        SystemSettings systemSettings = systemSettingsRepository.cachedSystemSettings();
        return QPlatformSystemSettings.builder()
                .baseSettings(systemSettings.getBaseSettings())
                .build();
    }
}

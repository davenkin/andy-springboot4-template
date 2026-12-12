package com.company.andy.feature.systemsettings.api.org.query;


// QueryService is used for querying data, which represent the "Q" of CQRS,
// QueryService can call repositories or directly use MongoTemplate to query database.

import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.systemsettings.domain.SystemSettings;
import com.company.andy.feature.systemsettings.domain.SystemSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static java.util.Objects.requireNonNull;

@Component
@RequiredArgsConstructor
public class SystemSettingsQueryService {
    private final SystemSettingsRepository systemSettingsRepository;

    public QSystemSettings getSystemSettings(OrgActor orgActor) {
        requireNonNull(orgActor, "orgActor must not be null.");

        SystemSettings systemSettings = systemSettingsRepository.cachedSystemSettings();
        return QSystemSettings.builder()
                .baseSettings(systemSettings.getBaseSettings())
                .build();
    }
}

package com.company.andy.feature.systemsettings.api.platform.command;

import com.company.andy.common.model.actor.PlatformActor;
import com.company.andy.feature.systemsettings.domain.SystemSettings;
import com.company.andy.feature.systemsettings.domain.SystemSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static java.util.Objects.requireNonNull;

// CommandService handles Command objects and orchestrates the processing flow.
// CommandService should not contain business logic but delegate to AggregateRoot or DomainService.
// CommandService represents the "C" in CQRS
// Here PlatformSystemSettingsCommandService belongs to the Platform API plane and should be prefixed with "Platform".


@Slf4j
@Component
@RequiredArgsConstructor
public class PlatformSystemSettingsCommandService {
    private final SystemSettingsRepository systemSettingsRepository;

    @Transactional
    public void updateBaseSettings(PlatformUpdateSystemBaseSettingsCommand command, PlatformActor platformActor) {
        requireNonNull(platformActor, "platformActor must not be null");

        SystemSettings systemSettings = systemSettingsRepository.getSystemSettings();
        systemSettings.updateBaseSettings(command.baseSettings());
        systemSettingsRepository.save(systemSettings);
        log.info("System base settings updated.");
    }
}

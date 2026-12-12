package com.company.andy.feature.systemsettings.controller;

import com.company.andy.IntegrationTest;
import com.company.andy.common.model.actor.Actor;
import com.company.andy.feature.systemsettings.api.org.query.QSystemSettings;
import com.company.andy.feature.systemsettings.api.platform.command.PlatformUpdateSystemBaseSettingsCommand;
import com.company.andy.feature.systemsettings.domain.BaseSettings;
import com.company.andy.feature.systemsettings.domain.SystemSettings;
import com.company.andy.feature.systemsettings.domain.SystemSettingsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static com.company.andy.TestFixture.randomEmail;
import static com.company.andy.TestFixture.randomSupervisorActor;
import static com.company.andy.common.utils.Constants.SYSTEM_SETTINGS_CACHE;
import static com.company.andy.feature.systemsettings.domain.SystemSettings.SYSTEM_SETTINGS_ID;
import static java.time.Duration.ofMillis;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.parallel.ExecutionMode.SAME_THREAD;

@Execution(SAME_THREAD)
class PlatformSystemSettingsControllerTest extends IntegrationTest {

    @Autowired
    private SystemSettingsRepository systemSettingsRepository;

    @Test
    void should_get_system_settings() {
        // Prepare
        Actor actor = randomSupervisorActor();

        // Execute
        QSystemSettings qSystemSettings = restTestClient.get()
                .uri("/platform/system-settings").headers(bearerAuthHeaderOf(actor))
                .exchange().expectStatus().isOk()
                .expectBody(QSystemSettings.class).returnResult().getResponseBody();

        // Verify
        assertNotNull(qSystemSettings);
        SystemSettings systemSettings = systemSettingsRepository.getSystemSettings();
        assertNull(systemSettings.getOrgId()); // SystemSettings does not belong to any org
    }

    @Test
    void should_update_system_base_settings() {
        // Prepare
        Actor actor = randomSupervisorActor();
        PlatformUpdateSystemBaseSettingsCommand updateCommand = PlatformUpdateSystemBaseSettingsCommand.builder()
                .baseSettings(BaseSettings.builder().demoReservationNotificationEmails(List.of(randomEmail())).build())
                .build();

        // Execute
        restTestClient.put()
                .uri("/platform/system-settings/base-settings").headers(bearerAuthHeaderOf(actor))
                .body(updateCommand)
                .exchange().expectStatus().isOk();

        // Verify
        assertEquals(updateCommand.baseSettings().demoReservationNotificationEmails(),
                systemSettingsRepository.getSystemSettings().getBaseSettings().demoReservationNotificationEmails());
    }

    @Test
    void save_system_settings_should_evict_cache() {
        // Prepare
        Actor actor = randomSupervisorActor();
        QSystemSettings systemSettings = restTestClient.get()
                .uri("/platform/system-settings").headers(bearerAuthHeaderOf(actor))
                .exchange().expectStatus().isOk()
                .expectBody(QSystemSettings.class).returnResult().getResponseBody();
        assertNotNull(systemSettings);
        await().atMost(ofMillis(2000))
                .untilAsserted(() -> assertNotNull(cacheManager.getCache(SYSTEM_SETTINGS_CACHE).get(SYSTEM_SETTINGS_ID)));

        // Execute
        PlatformUpdateSystemBaseSettingsCommand updateCommand = PlatformUpdateSystemBaseSettingsCommand.builder()
                .baseSettings(BaseSettings.builder().demoReservationNotificationEmails(List.of(randomEmail())).build())
                .build();
        restTestClient.put()
                .uri("/platform/system-settings/base-settings").headers(bearerAuthHeaderOf(actor))
                .body(updateCommand)
                .exchange().expectStatus().isOk();

        // Verify
        await().atMost(ofMillis(2000))
                .untilAsserted(() -> assertNull(cacheManager.getCache(SYSTEM_SETTINGS_CACHE).get(SYSTEM_SETTINGS_ID)));
        QSystemSettings updatedCachedSettings = restTestClient.get()
                .uri("/platform/system-settings").headers(bearerAuthHeaderOf(actor))
                .exchange().expectStatus().isOk()
                .expectBody(QSystemSettings.class).returnResult().getResponseBody();
        assertNotNull(updatedCachedSettings);
        await().atMost(ofMillis(2000))
                .untilAsserted(() -> assertNotNull(cacheManager.getCache(SYSTEM_SETTINGS_CACHE).get(SYSTEM_SETTINGS_ID)));
    }
}
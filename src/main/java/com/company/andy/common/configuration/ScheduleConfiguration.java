package com.company.andy.common.configuration;

import com.company.andy.common.configuration.profile.DisableForLocalIT;
import com.company.andy.common.event.consume.RemoveOldConsumingEventsRunner;
import com.company.andy.common.event.publish.DomainEventPublisher;
import com.company.andy.common.event.publish.RemoveOldPublishingDomainEventsRunner;
import com.company.andy.common.model.actor.Actor;
import com.company.andy.common.security.CurrentActorService;
import com.company.andy.common.utils.SilentExecutor;
import com.company.andy.feature.equipment.domain.runner.RemindForEquipmentMaintenanceRunner;
import com.company.andy.feature.maintenance.domain.runner.RemoveOldMaintenanceRecordsRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import static com.company.andy.common.model.actor.Actor.createSchedulerActor;
import static net.javacrumbs.shedlock.core.LockAssert.assertLocked;

// Disabled for integration tests,
// as we don't want to run schedulers in integration tests.

@Slf4j
@EnableScheduling
@DisableForLocalIT
@RequiredArgsConstructor
@Configuration(proxyBeanMethods = false)
@EnableSchedulerLock(defaultLockAtMostFor = "PT24H", defaultLockAtLeastFor = "PT10S")
public class ScheduleConfiguration {
    private final DomainEventPublisher domainEventPublisher;
    private final RemindForEquipmentMaintenanceRunner remindForEquipmentMaintenanceRunner;
    private final RemoveOldMaintenanceRecordsRunner removeOldMaintenanceRecordsRunner;
    private final RemoveOldConsumingEventsRunner removeOldConsumingEventsRunner;
    private final RemoveOldPublishingDomainEventsRunner removeOldPublishingDomainEventsRunner;

    // Runs every 5 minutes to publish staged DomainEvents in case the real time publishing mechanism fails
    // This job should not use @SchedulerLock as DomainEventPublisher.publishStagedDomainEvents() already uses an internal distributed lock
    @Scheduled(cron = "0 */5 * * * ?")
    public void houseKeepPublishStagedDomainEvents() {
        log.debug("Start house keep publish DomainEvents.");
        runAs("houseKeepPublishStagedDomainEvents", () -> domainEventPublisher.publishStagedDomainEvents(100));
    }

    // PublishingDomainEvent and ConsumingEvent are temporary and should be removed regularly
    @Scheduled(cron = "0 10 2 1 * ?")
    @SchedulerLock(name = "removeOldEvents", lockAtMostFor = "PT60M", lockAtLeastFor = "PT1M")
    public void removeOldDomainEvents() {
        assertLocked();
        SilentExecutor.execute(() -> runAs("removeOldPublishingDomainEvents", removeOldPublishingDomainEventsRunner::run));
        SilentExecutor.execute(() -> runAs("removeOldConsumingEvents", removeOldConsumingEventsRunner::run));
    }

    @Scheduled(cron = "0 10 2 1 * ?")
    @SchedulerLock(name = "remindForEquipmentMaintenance")
    public void remindForEquipmentMaintenance() {
        assertLocked();
        runAs("remindForEquipmentMaintenance", remindForEquipmentMaintenanceRunner::run);
    }

    @Scheduled(cron = "0 0 2 1 * ?")
    @SchedulerLock(name = "removeOldMaintenanceRecords")
    public void removeOldMaintenanceRecords() {
        assertLocked();
        runAs("removeOldMaintenanceRecords", this.removeOldMaintenanceRecordsRunner::run);
    }

    private void runAs(String schedulerName, Runnable runnable) {
        Actor actor = createSchedulerActor(schedulerName);
        CurrentActorService.runWithActor(actor, runnable);
    }

    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("scheduler-");
        scheduler.setRemoveOnCancelPolicy(true);
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(30);
        scheduler.initialize();
        return scheduler;
    }

}



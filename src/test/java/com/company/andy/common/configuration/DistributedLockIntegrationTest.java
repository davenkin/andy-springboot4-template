package com.company.andy.common.configuration;

import com.company.andy.IntegrationTest;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockingTaskExecutor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.concurrent.atomic.AtomicInteger;

import static java.time.Duration.ofMillis;
import static java.time.Duration.ofMinutes;
import static java.time.Instant.now;
import static org.apache.commons.lang3.RandomStringUtils.secure;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DistributedLockIntegrationTest extends IntegrationTest {

    @Autowired
    private LockingTaskExecutor lockingTaskExecutor;

    @Test
    void distributed_lock_should_prevent_concurrent_execution() {
        AtomicInteger counter = new AtomicInteger(0);
        LockConfiguration lockConfiguration = new LockConfiguration(now(), secure().nextAlphanumeric(10), ofMinutes(5), ofMillis(2000));
        lockingTaskExecutor.executeWithLock((Runnable) () -> counter.addAndGet(1), lockConfiguration);
        lockingTaskExecutor.executeWithLock((Runnable) () -> counter.addAndGet(1), lockConfiguration);

        assertEquals(1, counter.get());
    }
}

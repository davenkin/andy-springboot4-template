package com.company.andy.common.ratelimiter;

import com.company.andy.IntegrationTest;
import com.company.andy.common.exception.ServiceException;
import com.company.andy.feature.organization.domain.Organization;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;
import java.util.stream.IntStream;

import static com.company.andy.common.exception.CommonErrorCode.TOO_MANY_REQUESTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RedisRateLimiterIntegrationTest extends IntegrationTest {

    @Test
    public void should_limit_rate_for_global_key() {
        RedisRateLimiter redisRateLimiter = new RedisRateLimiter(stringRedisTemplate, commonProperties);
        ReflectionTestUtils.setField(redisRateLimiter, "enabled", true);
        String key = UUID.randomUUID().toString();
        redisRateLimiter.applyFor(key, 5);
        ServiceException serviceException = assertThrows(ServiceException.class,
                () -> IntStream.range(0, 10).forEach(value -> redisRateLimiter.applyFor(key, 5)));
        assertEquals(TOO_MANY_REQUESTS, serviceException.getCode());
    }

    @Test
    public void should_limit_rate_for_org_key() {
        RedisRateLimiter redisRateLimiter = new RedisRateLimiter(stringRedisTemplate, commonProperties);
        ReflectionTestUtils.setField(redisRateLimiter, "enabled", true);
        String key = UUID.randomUUID().toString();
        String orgId = Organization.newOrganizationId();
        redisRateLimiter.applyFor(orgId, key, 5);
        ServiceException serviceException = assertThrows(ServiceException.class,
                () -> IntStream.range(0, 10).forEach(value -> redisRateLimiter.applyFor(orgId, key, 5)));
        assertEquals(TOO_MANY_REQUESTS, serviceException.getCode());
    }
}
package com.company.andy.common.model.actor;

import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.NullMarked;

import static com.company.andy.common.model.actor.ActorOriginChannel.*;
import static com.company.andy.common.utils.CommonUtils.requireNonBlank;
import static java.util.Objects.requireNonNull;

@NullMarked
public record ActorOrigin(ActorOriginChannel type, String originId) {

    public static ActorOrigin fromOrgApiCall(HttpServletRequest request) {
        return fromApiCall(request, ORG_API);
    }

    public static ActorOrigin fromPlatformApiCall(HttpServletRequest request) {
        return fromApiCall(request, PLATFORM_API);
    }

    public static ActorOrigin fromDeviceApiCall(HttpServletRequest request) {
        return fromApiCall(request, DEVICE_API);
    }

    public static ActorOrigin fromApiCall(HttpServletRequest request, ActorOriginChannel channel) {
        requireNonNull(request, "request must not be null.");
        requireNonNull(channel, "channel must not be null.");

        String httpMethod = request.getMethod();
        String path = request.getRequestURI();
        return new ActorOrigin(channel, "%s[%s]".formatted(httpMethod, path));
    }

    public static ActorOrigin fromScheduler(String schedulerName) {
        requireNonBlank(schedulerName, "schedulerName must not be blank.");
        return new ActorOrigin(SCHEDULED_JOB, schedulerName);
    }

    public static ActorOrigin fromEvent(String eventClass, String eventId) {
        requireNonBlank(eventClass, "eventClass must not be blank.");
        requireNonBlank(eventId, "eventId must not be blank.");
        return new ActorOrigin(EVENT, "%s[%s]".formatted(eventClass, eventId));
    }

    public static ActorOrigin fromInternal(String name) {
        requireNonBlank(name, "name must not be blank.");
        return new ActorOrigin(INTERNAL, name);
    }

    @Override
    public String toString() {
        return "%s:%s".formatted(type, originId);
    }
}

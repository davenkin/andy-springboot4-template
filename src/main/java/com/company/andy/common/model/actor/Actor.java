package com.company.andy.common.model.actor;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.FieldNameConstants;

import java.time.Instant;

import static com.company.andy.common.model.actor.ActorOrigin.fromScheduledJob;
import static com.company.andy.common.model.actor.PrincipalType.*;
import static com.company.andy.common.utils.CommonUtils.requireNonBlank;
import static java.util.Objects.requireNonNull;
import static lombok.AccessLevel.PROTECTED;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true)
@JsonSubTypes(value = {
        @JsonSubTypes.Type(value = OrgActor.class, name = "ORG"),
        @JsonSubTypes.Type(value = PlatformActor.class, name = "PLATFORM"),
        @JsonSubTypes.Type(value = DeviceActor.class, name = "DEVICE")
})

@Getter
@ToString
@EqualsAndHashCode
@FieldNameConstants
@NoArgsConstructor(access = PROTECTED)
public abstract class Actor {
    private String id;
    private String name;
    private ActorType type;
    private PrincipalType principalType;
    private ActorOrigin origin;
    private Instant createdAt;

    protected Actor(String id, String name, ActorType type, PrincipalType principalType, ActorOrigin origin) {
        requireNonBlank(id, "id must not be blank.");
        requireNonNull(type, "type must not be null.");
        requireNonNull(principalType, "principalType must not be null.");
        requireNonNull(origin, "origin must not be null.");

        this.id = id;
        this.name = name;
        this.type = type;
        this.principalType = principalType;
        this.origin = origin;
        this.createdAt = Instant.now();
    }

    public static OrgActor createMemberActor(String memberId,
                                             String memberName,
                                             String orgId,
                                             ActorOrigin origin) {
        return new OrgActor(memberId, memberName, orgId, MEMBER, origin);
    }

    public static OrgActor createOrgServiceClientActor(String clientId,
                                                       String orgId,
                                                       ActorOrigin origin) {
        return new OrgActor(clientId, null, orgId, ORG_SERVICE_CLIENT, origin);
    }

    public static OrgActor createSupervisorActorForOrg(String supervisorId,
                                                       String name,
                                                       String orgId,
                                                       ActorOrigin origin) {
        return new OrgActor(supervisorId, name, orgId, SUPERVISOR, origin);
    }

    public static OrgActor createPlatformServiceClientActorForOrg(String clientId,
                                                                  String orgId,
                                                                  ActorOrigin origin) {
        return new OrgActor(clientId, null, orgId, PLATFORM_SERVICE_CLIENT, origin);
    }

    public static PlatformActor createSupervisorActor(String supervisorId,
                                                      String name,
                                                      ActorOrigin origin) {
        return new PlatformActor(supervisorId, name, SUPERVISOR, origin);
    }

    public static PlatformActor createPlatformServiceClientActor(String clientId, ActorOrigin origin) {

        return new PlatformActor(clientId, null, PLATFORM_SERVICE_CLIENT, origin);
    }

    public static PlatformActor createScheduledJobActor(String jobName) {
        return new PlatformActor(jobName, jobName, ROBOT, fromScheduledJob(jobName));
    }

    public static PlatformActor createEventHandlerActor(String handlerName, ActorOrigin origin) {
        return new PlatformActor(handlerName, handlerName, ROBOT, origin);
    }

    public static DeviceActor createDeviceActor(String deviceId, ActorOrigin origin) {
        return new DeviceActor(deviceId, origin);
    }

    public static PlatformActor createAnonymousActor(ActorOrigin origin) {
        return new PlatformActor(ANONYMOUS.name(), null, ANONYMOUS, origin);
    }

    public boolean isHuman() {
        return this.principalType == MEMBER || this.principalType == SUPERVISOR;
    }
}

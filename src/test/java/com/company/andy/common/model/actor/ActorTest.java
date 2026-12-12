package com.company.andy.common.model.actor;

import com.company.andy.common.security.CurrentActorService;
import com.company.andy.feature.member.domain.Member;
import com.company.andy.feature.organization.domain.Organization;
import org.junit.jupiter.api.Test;

import static com.company.andy.TestFixture.*;
import static com.company.andy.common.model.actor.ActorType.ORG;
import static com.company.andy.common.model.actor.ActorType.PLATFORM;
import static com.company.andy.common.model.actor.PrincipalType.*;
import static org.junit.jupiter.api.Assertions.*;

class ActorTest {

    @Test
    void should_create_member_actor() {
        String memberId = Member.newMemberId();
        String memberName = randomUserName();
        String orgId = Organization.newOrganizationId();

        OrgActor actor = Actor.createMemberActor(memberId, memberName, orgId, RANDOM_ACTOR_ORIGIN);

        assertEquals(memberId, actor.getId());
        assertEquals(memberName, actor.getName());
        assertEquals(orgId, actor.getOrgId());
        assertEquals(memberId, actor.requireMemberId());
        assertEquals(ORG, actor.getType());
        assertEquals(MEMBER, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_org_service_client_actor() {
        String clientId = randomServiceClientId();
        String orgId = Organization.newOrganizationId();

        OrgActor actor = Actor.createOrgServiceClientActor(clientId, orgId, RANDOM_ACTOR_ORIGIN);

        assertEquals(clientId, actor.getId());
        assertNull(actor.getName());
        assertEquals(orgId, actor.getOrgId());
        assertThrows(IllegalStateException.class, actor::requireMemberId);
        assertEquals(ORG, actor.getType());
        assertEquals(ORG_SERVICE_CLIENT, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_supervisor_actor_for_org() {
        String supervisorId = randomSupervisorId();
        String name = randomUserName();
        String orgId = Organization.newOrganizationId();

        OrgActor actor = Actor.createSupervisorActorForOrg(supervisorId, name, orgId, RANDOM_ACTOR_ORIGIN);

        assertEquals(supervisorId, actor.getId());
        assertEquals(name, actor.getName());
        assertEquals(orgId, actor.getOrgId());
        assertThrows(IllegalStateException.class, actor::requireMemberId);
        assertEquals(ORG, actor.getType());
        assertEquals(SUPERVISOR, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_platform_actor_for_org() {
        String clientId = randomServiceClientId();
        String orgId = Organization.newOrganizationId();

        OrgActor actor = Actor.createPlatformServiceClientActorForOrg(clientId, orgId, RANDOM_ACTOR_ORIGIN);

        assertEquals(clientId, actor.getId());
        assertNull(actor.getName());
        assertEquals(orgId, actor.getOrgId());
        assertThrows(IllegalStateException.class, actor::requireMemberId);
        assertEquals(ORG, actor.getType());
        assertEquals(PLATFORM_SERVICE_CLIENT, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_supervisor_actor() {
        String supervisorId = randomSupervisorId();
        String name = randomUserName();

        PlatformActor actor = Actor.createSupervisorActor(supervisorId, name, RANDOM_ACTOR_ORIGIN);

        assertEquals(supervisorId, actor.getId());
        assertEquals(name, actor.getName());
        assertEquals(supervisorId, actor.requireSupervisorId());
        assertEquals(PLATFORM, actor.getType());
        assertEquals(SUPERVISOR, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_platform_service_client_actor() {
        String clientId = randomServiceClientId();

        PlatformActor actor = Actor.createPlatformServiceClientActor(clientId, RANDOM_ACTOR_ORIGIN);

        assertEquals(clientId, actor.getId());
        assertNull(actor.getName());
        assertThrows(IllegalStateException.class, actor::requireSupervisorId);
        assertEquals(PLATFORM, actor.getType());
        assertEquals(PLATFORM_SERVICE_CLIENT, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_scheduled_job_actor() {
        String jobName = "some-scheduled-job-name";

        PlatformActor actor = Actor.createScheduledJobActor(jobName);

        assertEquals(jobName, actor.getId());
        assertEquals(jobName, actor.getName());
        assertThrows(IllegalStateException.class, actor::requireSupervisorId);
        assertEquals(PLATFORM, actor.getType());
        assertEquals(ROBOT, actor.getPrincipalType());
        assertEquals(jobName, actor.getOrigin().originId());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_event_handler_actor() {
        String handlerName = "some-event-handler-name";

        PlatformActor actor = Actor.createEventHandlerActor(handlerName, RANDOM_ACTOR_ORIGIN);

        assertEquals(handlerName, actor.getId());
        assertEquals(handlerName, actor.getName());
        assertThrows(IllegalStateException.class, actor::requireSupervisorId);
        assertEquals(PLATFORM, actor.getType());
        assertEquals(ROBOT, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_device_actor() {
        String deviceId = "some-device-id";

        DeviceActor actor = Actor.createDeviceActor(deviceId, RANDOM_ACTOR_ORIGIN);

        assertEquals(deviceId, actor.getId());
        assertNull(actor.getName());
        assertEquals(deviceId, actor.getDeviceId());
        assertEquals(ActorType.DEVICE, actor.getType());
        assertEquals(PrincipalType.DEVICE, actor.getPrincipalType());
        assertEquals(RANDOM_ACTOR_ORIGIN, actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_create_anonymous_actor() {
        PlatformActor actor = Actor.createAnonymousActor(RANDOM_ACTOR_ORIGIN);

        assertEquals(ANONYMOUS.name(), actor.getId());
        assertNull(actor.getName());
        assertEquals(PLATFORM, actor.getType());
        assertEquals(ANONYMOUS, actor.getPrincipalType());
        assertNotNull(actor.getOrigin());
        assertNotNull(actor.getCreatedAt());
    }

    @Test
    void should_not_run_with_actor_if_actor_is_already_set_for_current_thread() {
        CurrentActorService.setActor(randomMemberActor());
        assertThrows(RuntimeException.class, () -> CurrentActorService.runWithActor(randomMemberActor(), () -> {
        }));
        CurrentActorService.clearActor();
    }

}
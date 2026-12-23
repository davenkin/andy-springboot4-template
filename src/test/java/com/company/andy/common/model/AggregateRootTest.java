package com.company.andy.common.model;

import com.company.andy.common.event.DomainEvent;
import com.company.andy.common.event.DomainEventType;
import com.company.andy.common.model.actor.Actor;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.common.security.CurrentActorService;
import org.junit.jupiter.api.Test;

import static com.company.andy.TestFixture.randomMemberActor;
import static com.company.andy.TestFixture.randomSupervisorActor;
import static com.company.andy.feature.organization.domain.Organization.newOrganizationId;
import static org.junit.jupiter.api.Assertions.*;

class AggregateRootTest {

    @Test
    public void should_create_org_level_ar_with_org_id() {
        OrgActor actor = randomMemberActor();
        CurrentActorService.runWithActor(actor, () -> {
            String id = "some-id";
            AggregateRoot ar = new AggregateRoot(id, actor.getOrgId()) {
            };

            assertEquals(id, ar.getId());
            assertEquals(actor.getOrgId(), ar.getOrgId());
            assertNotNull(ar.getCreatedAt());
            assertNotNull(ar.getCreator());
            assertNotNull(ar.getCreatorId());
            assertNotNull(ar.getCreatorName());
            assertEquals(ar.getCreatorId(), ar.getCreator().getId());
            assertEquals(ar.getCreatorId(), actor.getId());
            assertEquals(ar.getCreatorName(), actor.getName());
        });
    }

    @Test
    void should_not_create_platform_level_ar_with_passed_org_id() {
        assertThrows(UnsupportedOperationException.class, () -> new AggregateRoot("some-id", newOrganizationId()) {
            @Override
            protected boolean isPlatformObject() {
                return true;
            }
        });
    }

    @Test
    public void should_create_platform_level_ar() {
        Actor actor = randomSupervisorActor();
        CurrentActorService.runWithActor(actor, () -> {
            String id = "some-id";
            AggregateRoot ar = new AggregateRoot(id) {
                @Override
                protected boolean isPlatformObject() {
                    return true;
                }
            };

            assertEquals(id, ar.getId());
            assertNull(ar.getOrgId());
            assertNotNull(ar.getCreatedAt());
            assertNotNull(ar.getCreator());
            assertNotNull(ar.getCreatorId());
            assertNotNull(ar.getCreatorName());
        });
    }

    @Test
    void should_not_create_org_level_ar_without_passed_org_id() {
        assertThrows(UnsupportedOperationException.class, () -> new AggregateRoot("some-id") {
        });
    }

    @Test
    void should_raise_domain_event() {
        AggregateRoot ar = new AggregateRoot("some-id", newOrganizationId()) {
        };

        assertNull(ar.getDomainEvents());

        ar.raiseDomainEvent(new DomainEvent(DomainEventType.EQUIPMENT_CREATED_EVENT, ar) {
        });

        assertEquals(1, ar.getDomainEvents().size());

        ar.clearDomainEvents();
        assertNull(ar.getDomainEvents());
    }

}
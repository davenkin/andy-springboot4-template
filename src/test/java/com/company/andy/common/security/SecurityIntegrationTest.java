package com.company.andy.common.security;

import static com.company.andy.TestFixture.RANDOM_ACTOR_ORIGIN;
import static com.company.andy.TestFixture.randomServiceClientId;
import static com.company.andy.TestFixture.randomSupervisorActor;
import static com.company.andy.common.exception.CommonErrorCode.AUTHENTICATION_FAILED;
import static com.company.andy.common.utils.Constants.ORG_ID_HEADER;
import static com.company.andy.feature.equipment.EquipmentTestFixture.randomCreateEquipmentCommand;
import static com.company.andy.feature.organization.domain.Organization.newOrganizationId;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.company.andy.IntegrationTest;
import com.company.andy.common.exception.ApiError;
import com.company.andy.common.exception.QApiErrorResponse;
import com.company.andy.common.model.actor.Actor;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.common.utils.ResponseId;
import com.company.andy.feature.demoreservation.api.platform.query.PlatformPageDemoReservationsQuery;
import com.company.andy.feature.equipment.domain.EquipmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityIntegrationTest extends IntegrationTest {
    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    void should_throw_401_error_if_jwt_not_provided_for_org_api() {
        QApiErrorResponse response = restTestClient.post()
                .uri("/equipments")
                .body(randomCreateEquipmentCommand())
                .exchange().expectStatus().isUnauthorized()
                .expectBody(QApiErrorResponse.class).returnResult().getResponseBody();

        ApiError error = response.error();
        assertEquals(401, error.status());
        assertEquals(AUTHENTICATION_FAILED.name(), error.code());
    }

    @Test
    void should_throw_401_error_if_jwt_not_provided_for_platform_api() {
        QApiErrorResponse response = restTestClient.post()
                .uri("/platform/demo-reservations/paged")
                .body(PlatformPageDemoReservationsQuery.builder().pageSize(12).build())
                .exchange().expectStatus().isUnauthorized()
                .expectBody(QApiErrorResponse.class).returnResult().getResponseBody();

        ApiError error = response.error();
        assertEquals(401, error.status());
        assertEquals(AUTHENTICATION_FAILED.name(), error.code());
    }

    @Test
    void supervisor_should_impersonate_org_actor_for_org_api() {
        Actor actor = randomSupervisorActor();
        String orgId = newOrganizationId();

        String equipmentId = restTestClient.post()
                .uri("/equipments")
                .headers(bearerAuthHeaderOf(actor)).header(ORG_ID_HEADER, orgId)
                .body(randomCreateEquipmentCommand())
                .exchange().expectStatus().isCreated()
                .expectBody(ResponseId.class).returnResult().getResponseBody().id();

        assertEquals(orgId, equipmentRepository.byId(equipmentId).getOrgId());
    }

    @Test
    void org_service_client_should_impersonate_org_actor_for_org_api() {
        OrgActor actor = Actor.createOrgServiceClientActor(randomServiceClientId(), newOrganizationId(), RANDOM_ACTOR_ORIGIN);

        String equipmentId = restTestClient.post()
                .uri("/equipments")
                .headers(bearerAuthHeaderOf(actor)).header(ORG_ID_HEADER, actor.getOrgId())
                .body(randomCreateEquipmentCommand())
                .exchange().expectStatus().isCreated()
                .expectBody(ResponseId.class).returnResult().getResponseBody().id();

        assertEquals(actor.getOrgId(), equipmentRepository.byId(equipmentId).getOrgId());
    }

    @Test
    void platform_service_client_should_impersonate_org_actor_for_org_api() {
        Actor actor = Actor.createPlatformServiceClientActor(randomServiceClientId(), RANDOM_ACTOR_ORIGIN);
        String orgId = newOrganizationId();

        String equipmentId = restTestClient.post()
                .uri("/equipments")
                .headers(bearerAuthHeaderOf(actor)).header(ORG_ID_HEADER, orgId)
                .body(randomCreateEquipmentCommand())
                .exchange().expectStatus().isCreated()
                .expectBody(ResponseId.class).returnResult().getResponseBody().id();

        assertEquals(orgId, equipmentRepository.byId(equipmentId).getOrgId());
    }

    @Test
    void supervisor_should_get_401_error_if_both_jwt_org_id_and_org_id_header_missing_for_org_api() {
        Actor supervisorActor = randomSupervisorActor();

        restTestClient.post()
                .uri("/equipments")
                .headers(bearerAuthHeaderOf(supervisorActor))
                .body(randomCreateEquipmentCommand())
                .exchange().expectStatus().isUnauthorized();
    }

    @Test
    void org_actor_should_not_access_platform_api() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();

        restTestClient.post()
                .uri("/platform/demo-reservations/paged")
                .headers(bearerAuthHeaderOf(orgActor))
                .body(PlatformPageDemoReservationsQuery.builder().pageSize(12).build())
                .exchange().expectStatus().isUnauthorized();
    }
}

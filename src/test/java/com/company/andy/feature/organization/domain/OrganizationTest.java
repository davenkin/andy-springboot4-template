package com.company.andy.feature.organization.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrganizationTest {

    @Test
    void should_create_organization() {
        String orgName = "some org name";
        Organization org = new Organization(orgName);
        assertEquals(orgName, org.getName());
        assertEquals(org.getId(), org.getOrgId());
    }
}
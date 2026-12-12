package com.company.andy.support;

import com.company.andy.common.model.actor.Actor;
import com.company.andy.common.model.actor.OrgActor;

import static com.company.andy.TestFixture.RANDOM_ACTOR_ORIGIN;

public record TestingOrgAndMember(String orgId, String orgName, String memberId, String memberName) {
    public OrgActor toOrgActor() {
        return Actor.createMemberActor(memberId, memberName, orgId, RANDOM_ACTOR_ORIGIN);
    }
}

package com.company.andy.common.model.actor;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.function.Consumer;

import static com.company.andy.common.model.actor.ActorType.ORG;
import static com.company.andy.common.model.actor.PrincipalType.MEMBER;
import static com.company.andy.common.utils.CommonUtils.requireNonBlank;
import static lombok.AccessLevel.PRIVATE;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = PRIVATE, onConstructor_ = @JsonCreator)
public class OrgActor extends Actor {
    private String orgId;

    OrgActor(String id, String name, String orgId, PrincipalType principalType, ActorOrigin origin) {
        requireNonBlank(orgId, "orgId must not be blank.");

        super(id, name, ORG, principalType, origin);
        this.orgId = orgId;
    }

    public void ifMember(Consumer<String> memberIdConsumer) {
        if (this.getPrincipalType() == MEMBER) {
            memberIdConsumer.accept(this.getId());
        }
    }

    public String requireMemberId() {
        if (this.getPrincipalType() == MEMBER) {
            return this.getId();
        } else {
            throw new IllegalStateException("PrincipalType is not MEMBER but " + this.getPrincipalType() + ".");
        }
    }

}

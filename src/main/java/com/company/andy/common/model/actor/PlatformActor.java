package com.company.andy.common.model.actor;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.function.Consumer;

import static com.company.andy.common.model.actor.ActorType.PLATFORM;
import static com.company.andy.common.model.actor.PrincipalType.SUPERVISOR;
import static lombok.AccessLevel.PRIVATE;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = PRIVATE, onConstructor_ = @JsonCreator)
public class PlatformActor extends Actor {

    PlatformActor(String id, String name, PrincipalType principalType, ActorOrigin origin) {
        super(id, name, PLATFORM, principalType, origin);
    }

    public void ifSupervisor(Consumer<String> supervisorIdConsumer) {
        if (this.getPrincipalType() == SUPERVISOR) {
            supervisorIdConsumer.accept(this.getId());
        }
    }

    public String requireSupervisorId() {
        if (this.getPrincipalType() == SUPERVISOR) {
            return this.getId();
        } else {
            throw new IllegalStateException("PrincipalType is not SUPERVISOR but " + this.getPrincipalType() + ".");
        }
    }

}

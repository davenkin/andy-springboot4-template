package com.company.andy.common.model.actor;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import static lombok.AccessLevel.PRIVATE;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(access = PRIVATE, onConstructor_ = @JsonCreator)
public class DeviceActor extends Actor {

    DeviceActor(String id, ActorOrigin origin) {
        super(id, null, ActorType.DEVICE, PrincipalType.DEVICE, origin);
    }

    public String getDeviceId() {
        return this.getId();
    }
}

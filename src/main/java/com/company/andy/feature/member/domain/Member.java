package com.company.andy.feature.member.domain;

import com.company.andy.common.model.AggregateRoot;
import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

import static com.company.andy.common.utils.CommonUtils.requireNonBlank;
import static com.company.andy.common.utils.SnowflakeIdGenerator.newSnowflakeId;
import static com.company.andy.feature.member.domain.Member.MEMBER_COLLECTION;
import static lombok.AccessLevel.PRIVATE;

@Getter
@FieldNameConstants
@TypeAlias(MEMBER_COLLECTION)
@Document(MEMBER_COLLECTION)
@NoArgsConstructor(access = PRIVATE, onConstructor_ = @JsonCreator)
public class Member extends AggregateRoot {
    public final static String MEMBER_COLLECTION = "member";
    private String name;

    public Member(String name, String orgId) {
        requireNonBlank(name, "name must not be blank");
        requireNonBlank(orgId, "orgId must not be blank");

        super(newMemberId(), orgId);
        this.name = name;
    }

    public static String newMemberId() {
        return "MBR" + newSnowflakeId();
    }

}

package com.company.andy.feature.organization.domain;

import com.company.andy.common.model.AggregateRoot;
import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

import static com.company.andy.common.utils.CommonUtils.requireNonBlank;
import static com.company.andy.common.utils.SnowflakeIdGenerator.newSnowflakeId;
import static com.company.andy.feature.organization.domain.Organization.ORGANIZATION_COLLECTION;
import static lombok.AccessLevel.PRIVATE;


@Getter
@FieldNameConstants
@TypeAlias(ORGANIZATION_COLLECTION)
@Document(ORGANIZATION_COLLECTION)
@NoArgsConstructor(access = PRIVATE, onConstructor_ = @JsonCreator)
public class Organization extends AggregateRoot {
    public static final String ORGANIZATION_COLLECTION = "organization";
    private String name;

    public Organization(String name) {
        requireNonBlank(name, "name must not be blank");
        String orgId = newOrganizationId();
        super(orgId, orgId);
        this.name = name;
    }

    public static String newOrganizationId() {
        return "ORG" + newSnowflakeId();
    }
}

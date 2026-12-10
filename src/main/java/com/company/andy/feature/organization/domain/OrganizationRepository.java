package com.company.andy.feature.organization.domain;

import com.company.andy.common.mongo.AbstractMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

// Only AggregateRoot objects have corresponding Repository.
// All repositories should extend from AbstractMongoRepository.

@Repository
@RequiredArgsConstructor
public class OrganizationRepository extends AbstractMongoRepository<Organization> {
}

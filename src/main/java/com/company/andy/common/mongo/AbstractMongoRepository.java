package com.company.andy.common.mongo;

import com.company.andy.common.event.DomainEvent;
import com.company.andy.common.event.publish.PublishingDomainEventDao;
import com.company.andy.common.exception.ServiceException;
import com.company.andy.common.model.AggregateRoot;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.company.andy.common.exception.CommonErrorCode.NOT_FOUND;
import static com.company.andy.common.exception.CommonErrorCode.NOT_SAME_ORG;
import static com.company.andy.common.utils.CommonUtils.requireNonBlank;
import static com.company.andy.common.utils.CommonUtils.singleParameterizedArgumentClassOf;
import static com.company.andy.common.utils.Constants.MONGO_ID;
import static com.company.andy.common.utils.NullableMapUtils.mapOf;
import static com.google.common.collect.ImmutableSet.toImmutableSet;
import static java.util.Comparator.comparing;
import static java.util.Objects.requireNonNull;
import static java.util.Optional.empty;
import static org.apache.commons.collections4.CollectionUtils.isEmpty;
import static org.apache.commons.collections4.CollectionUtils.isNotEmpty;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

// Base class for all repositories
// Repository is per AggregateRoot type
// Only subclasses of AggregateRoot can have Repository

@SuppressWarnings("unchecked")
@Slf4j
public abstract class AbstractMongoRepository<AR extends AggregateRoot> {
    private final Class<?> arClass;

    @Autowired
    protected MongoTemplate mongoTemplate;

    @Autowired
    private PublishingDomainEventDao publishingDomainEventDao;

    protected AbstractMongoRepository() {
        this.arClass = singleParameterizedArgumentClassOf(this.getClass());
    }

    @PostConstruct
    void validate() {
        requireNonNull(mongoTemplate, "mongoTemplate must not be null.");
        requireNonNull(publishingDomainEventDao, "publishingDomainEventDao must not be null.");
    }

    @Transactional
    public void save(AR ar) {
        requireNonNull(ar, arType() + " must not be null.");
        requireNonBlank(ar.getId(), arType() + " ID must not be blank.");

        List<DomainEvent> events = ar.getDomainEvents();
        ar.clearDomainEvents();
        mongoTemplate.save(ar);
        stageDomainEvents(events);
    }

    @Transactional
    public void save(List<AR> ars) {
        if (isEmpty(ars)) {
            return;
        }
        checkSameOrg(ars);
        List<DomainEvent> allDomainEvents = new ArrayList<>();
        ars.forEach(ar -> {
            requireNonBlank(ar.getId(), arType() + " ID must not be blank.");

            List<DomainEvent> arEvents = ar.getDomainEvents();
            if (isNotEmpty(arEvents)) {
                allDomainEvents.addAll(arEvents);
            }
            ar.clearDomainEvents();
            mongoTemplate.save(ar);
        });

        stageDomainEvents(allDomainEvents);
    }

    @Transactional
    public void delete(AR ar) {
        requireNonNull(ar, arType() + " must not be null.");
        requireNonBlank(ar.getId(), arType() + " ID must not be blank.");

        mongoTemplate.remove(ar);
        stageDomainEvents(ar.getDomainEvents());
        ar.clearDomainEvents();
    }

    @Transactional
    public void delete(List<AR> ars) {
        if (isEmpty(ars)) {
            return;
        }
        checkSameOrg(ars);
        List<DomainEvent> allDomainEvents = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        ars.forEach(ar -> {
            requireNonBlank(ar.getId(), arType() + " ID must not be blank.");

            if (isNotEmpty(ar.getDomainEvents())) {
                allDomainEvents.addAll(ar.getDomainEvents());
            }
            ids.add(ar.getId());
            ar.clearDomainEvents();
        });

        mongoTemplate.remove(query(where(MONGO_ID).in(ids)), arClass);
        stageDomainEvents(allDomainEvents);
    }

    public AR byId(String id) {
        requireNonBlank(id, arType() + " ID must not be blank.");

        Object ar = mongoTemplate.findById(id, arClass);
        if (ar == null) {
            throw new ServiceException(NOT_FOUND, arType() + " not found.",
                    mapOf("type", arType(), "id", id));
        }

        return (AR) ar;
    }

    public Optional<AR> byIdOptional(String id) {
        requireNonBlank(id, arType() + " ID must not be blank.");

        Object ar = mongoTemplate.findById(id, arClass);
        return ar == null ? empty() : Optional.of((AR) ar);
    }

    public AR byId(String id, String orgId) {
        requireNonBlank(id, arType() + " ID must not be blank.");
        requireNonBlank(orgId, "orgId must not be blank.");

        AR ar = this.byId(id);
        if (Objects.equals(ar.getOrgId(), orgId)) {
            return ar;
        }

        throw new ServiceException(NOT_FOUND, arType() + " not found.",
                mapOf("type", arType(), "id", id, "orgId", orgId));
    }

    public Optional<AR> byIdOptional(String id, String orgId) {
        requireNonBlank(orgId, "orgId must not be blank.");
        requireNonBlank(id, arType() + " ID must not be blank.");

        Optional<AR> ar = byIdOptional(id);
        return ar.isPresent() && Objects.equals(ar.get().getOrgId(), orgId) ? ar : empty();
    }

    public boolean exists(String id) {
        requireNonBlank(id, arType() + " ID must not be blank.");

        Query query = query(where(MONGO_ID).is(id));
        return mongoTemplate.exists(query, arClass);
    }

    public boolean exists(String id, String orgId) {
        requireNonBlank(orgId, "orgId must not be blank.");
        requireNonBlank(id, arType() + " ID must not be blank.");

        Query query = query(where(AggregateRoot.Fields.orgId).is(orgId).and(MONGO_ID).is(id));
        return mongoTemplate.exists(query, arClass);
    }

    private String arType() {
        return this.arClass.getSimpleName();
    }

    private void stageDomainEvents(List<DomainEvent> events) {
        if (isNotEmpty(events)) {
            List<DomainEvent> orderedEvents = events.stream().sorted(comparing(DomainEvent::getRaisedAt)).toList();
            publishingDomainEventDao.stage(orderedEvents);
        }
    }

    private void checkSameOrg(Collection<AR> ars) {
        Set<String> orgIdS = ars.stream().map(AR::getOrgId).collect(toImmutableSet());
        if (orgIdS.size() >= 2) {
            Set<String> allArIds = ars.stream().map(AggregateRoot::getId).collect(toImmutableSet());
            throw new ServiceException(NOT_SAME_ORG, "All " + arType() + "s should belong to the same organization.", "arIds", allArIds);
        }
    }
}

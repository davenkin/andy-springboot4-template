package com.company.andy.common.event.publish;

import com.company.andy.common.configuration.property.CommonProperties;
import com.mongodb.client.result.DeleteResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;

import static com.company.andy.common.event.publish.PublishingDomainEvent.Fields.raisedAt;
import static com.company.andy.common.utils.Constants.PUBLISHING_EVENT_COLLECTION;
import static java.time.Instant.now;
import static java.time.temporal.ChronoUnit.DAYS;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Slf4j
@Component
@RequiredArgsConstructor
public class RemoveOldPublishingDomainEventsRunner {
    private final MongoTemplate mongoTemplate;
    private final CommonProperties commonProperties;

    @Retryable(multiplier = 3, maxRetries = 3)
    public void run() {
        int olderThanDays = commonProperties.publishingDomainEventKeepDays();
        log.info("Start remove old PublishingDomainEvents from MongoDB.");
        Query query = Query.query(where(raisedAt).lt(now().minus(olderThanDays, DAYS)));
        DeleteResult result = mongoTemplate.remove(query, PUBLISHING_EVENT_COLLECTION);
        log.info("Removed {} old PublishingDomainEvents which are more than {} days old from MongoDB.", result.getDeletedCount(), olderThanDays);
    }

}

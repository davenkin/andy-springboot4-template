package com.company.andy.common.event;

import com.company.andy.IntegrationTest;
import com.company.andy.common.event.consume.ConsumingEvent;
import com.company.andy.common.event.consume.ConsumingEventDao;
import com.company.andy.common.event.consume.RemoveOldConsumingEventsRunner;
import com.company.andy.common.event.publish.PublishingDomainEventDao;
import com.company.andy.common.event.publish.RemoveOldPublishingDomainEventsRunner;
import com.company.andy.common.model.actor.OrgActor;
import com.company.andy.feature.equipment.domain.Equipment;
import com.company.andy.feature.equipment.domain.event.EquipmentCreatedEvent;
import com.company.andy.feature.equipment.eventhandler.EquipmentCreatedEventHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static com.company.andy.feature.equipment.EquipmentTestFixture.randomEquipmentName;
import static java.time.Instant.now;
import static java.time.temporal.ChronoUnit.DAYS;
import static org.junit.jupiter.api.Assertions.*;

class RemoveOldConsumingEventsRunnerIntegrationTest extends IntegrationTest {
    @Autowired
    private ConsumingEventDao consumingEventDao;

    @Autowired
    private PublishingDomainEventDao publishingDomainEventDao;

    @Autowired
    private RemoveOldPublishingDomainEventsRunner removeOldPublishingDomainEventsRunner;

    @Autowired
    private RemoveOldConsumingEventsRunner removeOldConsumingEventsRunner;

    @Autowired
    private EquipmentCreatedEventHandler equipmentCreatedEventHandler;

    @Test
    void should_remove_old_publishing_domain_events_from_mongo() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        EquipmentCreatedEvent event1 = new EquipmentCreatedEvent(new Equipment(randomEquipmentName(), orgActor.getOrgId()));
        EquipmentCreatedEvent event2 = new EquipmentCreatedEvent(new Equipment(randomEquipmentName(), orgActor.getOrgId()));
        ReflectionTestUtils.setField(event1, DomainEvent.Fields.raisedAt, now().minus(commonProperties.publishingDomainEventKeepDays() + 10, DAYS));
        ReflectionTestUtils.setField(event2, DomainEvent.Fields.raisedAt, now().minus(commonProperties.publishingDomainEventKeepDays() - 10, DAYS));
        publishingDomainEventDao.stage(List.of(event1, event2));
        assertNotNull(publishingDomainEventDao.byId(event1.getId()));
        assertNotNull(publishingDomainEventDao.byId(event2.getId()));

        removeOldPublishingDomainEventsRunner.run();

        assertNull(publishingDomainEventDao.byId(event1.getId()));
        assertNotNull(publishingDomainEventDao.byId(event2.getId()));
    }

    @Test
    void should_remove_old_consuming_events_from_mongo() {
        OrgActor orgActor = createTestingOrgAndMember().toOrgActor();
        EquipmentCreatedEvent event1 = new EquipmentCreatedEvent(new Equipment(randomEquipmentName(), orgActor.getOrgId()));
        EquipmentCreatedEvent event2 = new EquipmentCreatedEvent(new Equipment(randomEquipmentName(), orgActor.getOrgId()));
        ConsumingEvent consumingEvent1 = new ConsumingEvent(event1.getId(), event1);
        ConsumingEvent consumingEvent2 = new ConsumingEvent(event2.getId(), event1);
        ReflectionTestUtils.setField(consumingEvent1, ConsumingEvent.Fields.consumedAt, now().minus(commonProperties.publishingDomainEventKeepDays() + 10, DAYS));
        ReflectionTestUtils.setField(consumingEvent2, ConsumingEvent.Fields.consumedAt, now().minus(commonProperties.publishingDomainEventKeepDays() - 10, DAYS));
        consumingEventDao.markEventAsConsumedByHandler(consumingEvent1, equipmentCreatedEventHandler);
        consumingEventDao.markEventAsConsumedByHandler(consumingEvent2, equipmentCreatedEventHandler);
        assertTrue(consumingEventDao.exists(event1.getId(), equipmentCreatedEventHandler));
        assertTrue(consumingEventDao.exists(event2.getId(), equipmentCreatedEventHandler));

        removeOldConsumingEventsRunner.run();

        assertFalse(consumingEventDao.exists(event1.getId(), equipmentCreatedEventHandler));
        assertTrue(consumingEventDao.exists(event2.getId(), equipmentCreatedEventHandler));
    }
}
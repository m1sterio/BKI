package edu.rutmiit.demo.bureaurest.event;

import edu.rutmiit.demo.creditapicontract.dto.BorrowerResponse;
import edu.rutmiit.demo.events.BorrowerEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class BorrowerEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(BorrowerEventPublisher.class);
    private static final String SOURCE = "bureau-rest";

    private final RabbitTemplate rabbitTemplate;

    public BorrowerEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(BorrowerResponse borrower) {
        var event = new BorrowerEvent.Created(
                borrower.getId(),
                borrower.getFirstName(),
                borrower.getLastName(),
                borrower.getFullName(),
                borrower.getRegion(),
                borrower.getExternalId()
        );
        send(RoutingKeys.BORROWER_CREATED, event);
    }

    public void publishDeleted(BorrowerResponse borrower, int deletedRecordsCount) {
        var event = new BorrowerEvent.Deleted(
                borrower.getId(),
                borrower.getFullName(),
                deletedRecordsCount
        );
        send(RoutingKeys.BORROWER_DELETED, event);
    }

    private void send(String routingKey, BorrowerEvent event) {
        try {
            EventEnvelope<BorrowerEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}

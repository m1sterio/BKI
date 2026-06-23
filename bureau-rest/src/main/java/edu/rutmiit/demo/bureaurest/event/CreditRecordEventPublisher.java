package edu.rutmiit.demo.bureaurest.event;

import edu.rutmiit.demo.creditapicontract.dto.CreditRecordResponse;
import edu.rutmiit.demo.events.CreditRecordEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class CreditRecordEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CreditRecordEventPublisher.class);
    private static final String SOURCE = "bureau-rest";

    private final RabbitTemplate rabbitTemplate;

    public CreditRecordEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(CreditRecordResponse record) {
        var event = new CreditRecordEvent.Created(
                record.getId(),
                record.getBorrower() != null ? record.getBorrower().getId() : null,
                record.getBorrower() != null ? record.getBorrower().getFullName() : "Неизвестен",
                record.getType(),
                record.getAmount(),
                record.getCurrency(),
                record.getEventDate(),
                record.getCreditorName(),
                record.getStatus(),
                record.getContractReference()
        );
        send(RoutingKeys.CREDIT_RECORD_CREATED, event);
    }

    public void publishUpdated(CreditRecordResponse record) {
        var event = new CreditRecordEvent.Updated(
                record.getId(),
                record.getType(),
                record.getAmount(),
                record.getCurrency(),
                record.getEventDate(),
                record.getCreditorName(),
                record.getStatus(),
                record.getContractReference()
        );
        send(RoutingKeys.CREDIT_RECORD_UPDATED, event);
    }

    public void publishDeleted(Long recordId, String contractReference) {
        send(RoutingKeys.CREDIT_RECORD_DELETED, new CreditRecordEvent.Deleted(recordId, contractReference));
    }

    private void send(String routingKey, CreditRecordEvent event) {
        try {
            EventEnvelope<CreditRecordEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Событие отправлено: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}", routingKey, e.getMessage());
        }
    }
}

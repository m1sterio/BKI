package edu.rutmiit.demo.grpcenrichment.publisher;

import edu.rutmiit.demo.events.CreditRecordEvent;
import edu.rutmiit.demo.events.EventEnvelope;
import edu.rutmiit.demo.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EnrichmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EnrichmentEventPublisher.class);
    private static final String SOURCE = "grpc-enrichment-client";

    private final RabbitTemplate rabbitTemplate;

    public EnrichmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishEnriched(CreditRecordEvent.Enriched enrichedEvent) {
        try {
            EventEnvelope<CreditRecordEvent> envelope = EventEnvelope.wrap(
                    enrichedEvent, SOURCE, RoutingKeys.CREDIT_RECORD_ENRICHED);

            rabbitTemplate.convertAndSend(
                    RoutingKeys.EXCHANGE,
                    RoutingKeys.CREDIT_RECORD_ENRICHED,
                    envelope);

            log.info("Событие отправлено: {} [recordId={}, eventId={}]",
                    RoutingKeys.CREDIT_RECORD_ENRICHED,
                    enrichedEvent.recordId(),
                    envelope.metadata().eventId());

        } catch (Exception e) {
            log.error("Не удалось отправить событие {}: {}",
                    RoutingKeys.CREDIT_RECORD_ENRICHED, e.getMessage());
        }
    }
}

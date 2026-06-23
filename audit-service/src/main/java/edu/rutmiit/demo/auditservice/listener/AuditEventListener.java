package edu.rutmiit.demo.auditservice.listener;

import edu.rutmiit.demo.auditservice.model.AuditEntry;
import edu.rutmiit.demo.auditservice.storage.AuditStorage;
import edu.rutmiit.demo.events.BorrowerEvent;
import edu.rutmiit.demo.events.CreditRecordEvent;
import edu.rutmiit.demo.events.EventMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Component
public class AuditEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);

    private final AuditStorage auditStorage;
    private final JsonMapper jsonMapper;

    public AuditEventListener(AuditStorage auditStorage, JsonMapper jsonMapper) {
        this.auditStorage = auditStorage;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.audit.credit.events", messageConverter = "")
    public void handleEvent(Message message) {
        try {
            JsonNode root = jsonMapper.readTree(message.getBody());
            EventMetadata metadata = jsonMapper.treeToValue(root.get("metadata"), EventMetadata.class);

            if (auditStorage.isDuplicate(metadata.eventId())) {
                log.warn("Дубликат события пропущен: eventId={}", metadata.eventId());
                return;
            }

            String description = buildDescription(metadata.eventType(), root.get("payload"));

            AuditEntry entry = auditStorage.save(new AuditEntry(
                    0,
                    metadata.eventId(),
                    metadata.eventType(),
                    metadata.source(),
                    metadata.timestamp(),
                    Instant.now(),
                    description
            ));

            log.info("[AUDIT #{}] {} | {}", entry.sequenceNumber(), metadata.eventType(), description);

        } catch (Exception e) {
            log.error("Ошибка обработки события: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    private String buildDescription(String eventType, JsonNode payloadNode) throws Exception {
        return switch (eventType) {
            case "credit.record.created" -> {
                CreditRecordEvent.Created e = jsonMapper.treeToValue(payloadNode, CreditRecordEvent.Created.class);
                yield String.format("Создана запись id=%d (договор: %s), заёмщик: %s, тип: %s, сумма: %s %s",
                        e.recordId(), e.contractReference(), e.borrowerFullName(), e.type(), e.amount(), e.currency());
            }
            case "credit.record.updated" -> {
                CreditRecordEvent.Updated e = jsonMapper.treeToValue(payloadNode, CreditRecordEvent.Updated.class);
                yield String.format("Обновлена запись id=%d (договор: %s)", e.recordId(), e.contractReference());
            }
            case "credit.record.deleted" -> {
                CreditRecordEvent.Deleted e = jsonMapper.treeToValue(payloadNode, CreditRecordEvent.Deleted.class);
                yield String.format("Удалена запись id=%d (договор: %s)", e.recordId(), e.contractReference());
            }
            case "borrower.created" -> {
                BorrowerEvent.Created e = jsonMapper.treeToValue(payloadNode, BorrowerEvent.Created.class);
                yield String.format("Создан заёмщик «%s» (регион: %s, externalId: %s)",
                        e.fullName(), e.region(), e.externalId());
            }
            case "borrower.deleted" -> {
                BorrowerEvent.Deleted e = jsonMapper.treeToValue(payloadNode, BorrowerEvent.Deleted.class);
                yield String.format("Удалён заёмщик «%s» (удалено записей: %d)",
                        e.fullName(), e.deletedRecordsCount());
            }
            case "credit.record.enriched" -> {
                CreditRecordEvent.Enriched e = jsonMapper.treeToValue(payloadNode, CreditRecordEvent.Enriched.class);
                yield String.format("Запись обогащена id=%d (договор: %s): риск=%s, лимит=%s, нагрузка=%.1f%%, severity=%s",
                        e.recordId(), e.contractReference(), e.riskLevel(), e.recommendedLimit(),
                        e.debtBurdenPercent(), e.severity());
            }
            default -> "Неизвестное событие: " + eventType;
        };
    }
}

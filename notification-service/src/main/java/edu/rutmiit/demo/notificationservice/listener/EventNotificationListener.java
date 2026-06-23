package edu.rutmiit.demo.notificationservice.listener;

import edu.rutmiit.demo.events.*;
import edu.rutmiit.demo.notificationservice.config.RabbitMQConfig;
import edu.rutmiit.demo.notificationservice.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EventNotificationListener.class);

    private final NotificationWebSocketHandler webSocketHandler;
    private final JsonMapper jsonMapper;

    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    public EventNotificationListener(NotificationWebSocketHandler webSocketHandler,
                                     JsonMapper jsonMapper) {
        this.webSocketHandler = webSocketHandler;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATIONS_QUEUE, messageConverter = "")
    public void handleEvent(Message message) {
        try {
            byte[] body = message.getBody();
            JsonNode root = jsonMapper.readTree(body);

            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = jsonMapper.treeToValue(metaNode, EventMetadata.class);

            if (!processedEventIds.add(metadata.eventId())) {
                log.warn("Дубликат уведомления пропущен: eventId={}", metadata.eventId());
                return;
            }

            JsonNode payloadNode = root.get("payload");
            String title = buildTitle(metadata.eventType());
            String description = buildDescription(metadata.eventType(), payloadNode);
            String icon = resolveIcon(metadata.eventType());
            String level = resolveLevel(metadata.eventType());

            String notificationJson = jsonMapper.writeValueAsString(
                    new NotificationPayload(
                            "NOTIFICATION",
                            metadata.eventId(),
                            metadata.eventType(),
                            title,
                            description,
                            icon,
                            level,
                            metadata.source(),
                            metadata.timestamp().toString(),
                            Instant.now().toString()
                    )
            );

            webSocketHandler.broadcast(notificationJson);

            log.info("[NOTIFY] {} | {} (клиентов: {})",
                    metadata.eventType(), description, webSocketHandler.getActiveConnectionCount());

        } catch (Exception e) {
            log.error("Ошибка обработки события для уведомлений: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    private String buildTitle(String eventType) {
        return switch (eventType) {
            case "credit.record.created"   -> "Новая кредитная запись";
            case "credit.record.updated"   -> "Кредитная запись обновлена";
            case "credit.record.deleted"   -> "Кредитная запись удалена";
            case "credit.record.enriched"  -> "Аналитика кредитной записи";
            case "borrower.created"        -> "Новый заёмщик";
            case "borrower.deleted"        -> "Заёмщик удалён";
            default                          -> "Событие: " + eventType;
        };
    }

    private String buildDescription(String eventType, JsonNode payload) {
        try {
            return switch (eventType) {
                case "credit.record.created" -> {
                    CreditRecordEvent.Created e = jsonMapper.treeToValue(payload, CreditRecordEvent.Created.class);
                    yield "Создана запись «%s» на сумму %s %s, заёмщик: %s".formatted(
                            e.contractReference(), e.amount(), e.currency(), e.borrowerFullName());
                }
                case "credit.record.updated" -> {
                    CreditRecordEvent.Updated e = jsonMapper.treeToValue(payload, CreditRecordEvent.Updated.class);
                    yield "Обновлена запись id=%d «%s», статус: %s".formatted(
                            e.recordId(), e.contractReference(), e.status());
                }
                case "credit.record.deleted" -> {
                    CreditRecordEvent.Deleted e = jsonMapper.treeToValue(payload, CreditRecordEvent.Deleted.class);
                    yield "Удалена запись id=%d «%s»".formatted(e.recordId(), e.contractReference());
                }
                case "credit.record.enriched" -> {
                    CreditRecordEvent.Enriched e = jsonMapper.treeToValue(payload, CreditRecordEvent.Enriched.class);
                    yield "Запись «%s» — риск: %s, лимит: %s, долговая нагрузка: %.1f%%, серьёзность: %s".formatted(
                            e.contractReference(), e.riskLevel(), e.recommendedLimit(),
                            e.debtBurdenPercent(), e.severity());
                }
                case "borrower.created" -> {
                    BorrowerEvent.Created e = jsonMapper.treeToValue(payload, BorrowerEvent.Created.class);
                    yield "Создан заёмщик «%s» (регион: %s)".formatted(e.fullName(), e.region());
                }
                case "borrower.deleted" -> {
                    BorrowerEvent.Deleted e = jsonMapper.treeToValue(payload, BorrowerEvent.Deleted.class);
                    yield "Удалён заёмщик «%s» (удалено записей: %d)".formatted(
                            e.fullName(), e.deletedRecordsCount());
                }
                default -> "Неизвестное событие: " + eventType;
            };
        } catch (Exception e) {
            return "Событие " + eventType + " (ошибка парсинга)";
        }
    }

    private String resolveIcon(String eventType) {
        return switch (eventType) {
            case "credit.record.created"   -> "credit-plus";
            case "credit.record.updated"   -> "credit-edit";
            case "credit.record.deleted"   -> "credit-remove";
            case "credit.record.enriched"  -> "analytics";
            case "borrower.created"        -> "user-plus";
            case "borrower.deleted"        -> "user-remove";
            default                          -> "bell";
        };
    }

    private String resolveLevel(String eventType) {
        return switch (eventType) {
            case "credit.record.deleted", "borrower.deleted" -> "warning";
            case "credit.record.enriched"                    -> "info";
            default                                            -> "success";
        };
    }

    record NotificationPayload(
            String type,
            String eventId,
            String eventType,
            String title,
            String description,
            String icon,
            String level,
            String source,
            String eventTimestamp,
            String receivedAt
    ) {}
}

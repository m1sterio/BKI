package edu.rutmiit.demo.grpcenrichment.listener;

import edu.rutmiit.demo.events.CreditRecordEvent;
import edu.rutmiit.demo.events.EventMetadata;
import edu.rutmiit.demo.grpc.AnalyzeRecordRequest;
import edu.rutmiit.demo.grpc.CreditAnalysisResponse;
import edu.rutmiit.demo.grpc.CreditAnalyticsGrpc;
import edu.rutmiit.demo.grpcenrichment.publisher.EnrichmentEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;

@Component
public class CreditRecordCreatedListener {

    private static final Logger log = LoggerFactory.getLogger(CreditRecordCreatedListener.class);

    private final CreditAnalyticsGrpc.CreditAnalyticsBlockingStub analyticsStub;
    private final EnrichmentEventPublisher enrichmentPublisher;
    private final JsonMapper jsonMapper;

    public CreditRecordCreatedListener(CreditAnalyticsGrpc.CreditAnalyticsBlockingStub analyticsStub,
                                       EnrichmentEventPublisher enrichmentPublisher,
                                       JsonMapper jsonMapper) {
        this.analyticsStub = analyticsStub;
        this.enrichmentPublisher = enrichmentPublisher;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "q.enrichment.credit-record-created", messageConverter = "")
    public void handleCreditRecordCreated(Message message) {
        try {
            JsonNode root = jsonMapper.readTree(message.getBody());
            EventMetadata metadata = jsonMapper.treeToValue(root.get("metadata"), EventMetadata.class);
            CreditRecordEvent.Created created = jsonMapper.treeToValue(root.get("payload"), CreditRecordEvent.Created.class);

            log.info("Получено credit.record.created: recordId={}, договор={} [eventId={}]",
                    created.recordId(), created.contractReference(), metadata.eventId());

            AnalyzeRecordRequest grpcRequest = AnalyzeRecordRequest.newBuilder()
                    .setRecordId(created.recordId())
                    .setType(created.type() != null ? created.type() : "")
                    .setAmount(created.amount() != null ? created.amount().doubleValue() : 0)
                    .setCurrency(created.currency() != null ? created.currency() : "RUB")
                    .setEventDate(created.eventDate() != null ? created.eventDate().toString() : "")
                    .setStatus(created.status() != null ? created.status() : "")
                    .setCreditorName(created.creditorName() != null ? created.creditorName() : "")
                    .setBorrowerFullName(created.borrowerFullName() != null ? created.borrowerFullName() : "")
                    .setContractReference(created.contractReference() != null ? created.contractReference() : "")
                    .build();

            CreditAnalysisResponse grpcResponse = analyticsStub.analyzeRecord(grpcRequest);

            CreditRecordEvent.Enriched enriched = new CreditRecordEvent.Enriched(
                    grpcResponse.getRecordId(),
                    created.contractReference(),
                    grpcResponse.getRiskLevel(),
                    BigDecimal.valueOf(grpcResponse.getRecommendedLimit()),
                    grpcResponse.getDebtBurdenPercent(),
                    grpcResponse.getSeverity()
            );

            enrichmentPublisher.publishEnriched(enriched);
            log.info("Запись обогащена: recordId={}, риск={}, severity={}",
                    grpcResponse.getRecordId(), grpcResponse.getRiskLevel(), grpcResponse.getSeverity());

        } catch (io.grpc.StatusRuntimeException e) {
            log.error("gRPC ошибка: {} ({})", e.getStatus().getDescription(), e.getStatus().getCode());
            throw new RuntimeException("gRPC-вызов завершился ошибкой", e);
        } catch (Exception e) {
            log.error("Ошибка обработки credit.record.created: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }
}

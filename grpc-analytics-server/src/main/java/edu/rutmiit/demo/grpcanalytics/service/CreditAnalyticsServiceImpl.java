package edu.rutmiit.demo.grpcanalytics.service;

import edu.rutmiit.demo.grpc.AnalyzeRecordRequest;
import edu.rutmiit.demo.grpc.CreditAnalysisResponse;
import edu.rutmiit.demo.grpc.CreditAnalyticsGrpc;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreditAnalyticsServiceImpl extends CreditAnalyticsGrpc.CreditAnalyticsImplBase {

    private static final Logger log = LoggerFactory.getLogger(CreditAnalyticsServiceImpl.class);

    @Override
    public void analyzeRecord(AnalyzeRecordRequest request,
                              StreamObserver<CreditAnalysisResponse> responseObserver) {
        log.info("gRPC: анализ записи id={} type={} amount={} status={}",
                request.getRecordId(), request.getType(), request.getAmount(), request.getStatus());

        String riskLevel = classifyRisk(request.getType(), request.getAmount(), request.getStatus());
        double recommendedLimit = calculateRecommendedLimit(request.getAmount(), riskLevel);
        double debtBurden = calculateDebtBurden(request.getAmount(), riskLevel);
        String severity = classifySeverity(request.getType(), request.getStatus());

        CreditAnalysisResponse response = CreditAnalysisResponse.newBuilder()
                .setRecordId(request.getRecordId())
                .setRiskLevel(riskLevel)
                .setRecommendedLimit(recommendedLimit)
                .setDebtBurdenPercent(debtBurden)
                .setSeverity(severity)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private String classifyRisk(String type, double amount, String status) {
        if ("OVERDUE".equalsIgnoreCase(status) || "PAYMENT_LATE".equalsIgnoreCase(type)) {
            return "HIGH";
        }
        if (amount > 1_000_000) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private double calculateRecommendedLimit(double amount, String riskLevel) {
        return switch (riskLevel) {
            case "HIGH" -> Math.max(amount * 0.1, 50_000);
            case "MEDIUM" -> amount * 0.5;
            default -> amount * 1.2;
        };
    }

    private double calculateDebtBurden(double amount, String riskLevel) {
        double base = Math.min(amount / 100_000.0, 80.0);
        return switch (riskLevel) {
            case "HIGH" -> Math.min(base + 25, 95);
            case "MEDIUM" -> Math.min(base + 10, 70);
            default -> Math.min(base, 40);
        };
    }

    private String classifySeverity(String type, String status) {
        if ("PAYMENT_LATE".equalsIgnoreCase(type) || "OVERDUE".equalsIgnoreCase(status)) {
            return "CRITICAL";
        }
        if ("CREDIT_INQUIRY".equalsIgnoreCase(type)) {
            return "INFO";
        }
        return "WARNING";
    }
}

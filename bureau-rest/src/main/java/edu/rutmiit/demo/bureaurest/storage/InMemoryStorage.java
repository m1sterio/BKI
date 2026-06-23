package edu.rutmiit.demo.bureaurest.storage;

import edu.rutmiit.demo.creditapicontract.dto.BorrowerResponse;
import edu.rutmiit.demo.creditapicontract.dto.CreditRecordResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, BorrowerResponse> borrowers = new ConcurrentHashMap<>();
    public final Map<Long, CreditRecordResponse> creditRecords = new ConcurrentHashMap<>();

    public final AtomicLong borrowerSequence = new AtomicLong(0);
    public final AtomicLong creditRecordSequence = new AtomicLong(0);

    @PostConstruct
    public void init() {
        BorrowerResponse borrower1 = BorrowerResponse.builder()
                .id(borrowerSequence.incrementAndGet())
                .firstName("Иван")
                .lastName("Петров")
                .middleName("Сергеевич")
                .fullName("Петров Иван Сергеевич")
                .birthDate(LocalDate.of(1985, 3, 15))
                .region("Москва")
                .externalId("BRW-10001")
                .recordsCount(2)
                .build();

        BorrowerResponse borrower2 = BorrowerResponse.builder()
                .id(borrowerSequence.incrementAndGet())
                .firstName("Мария")
                .lastName("Сидорова")
                .fullName("Сидорова Мария")
                .birthDate(LocalDate.of(1992, 7, 22))
                .region("Санкт-Петербург")
                .externalId("BRW-10002")
                .recordsCount(1)
                .build();

        borrowers.put(borrower1.getId(), borrower1);
        borrowers.put(borrower2.getId(), borrower2);

        long r1 = creditRecordSequence.incrementAndGet();
        creditRecords.put(r1, CreditRecordResponse.builder()
                .id(r1)
                .type("LOAN_OPENED")
                .amount(new BigDecimal("1500000.00"))
                .currency("RUB")
                .eventDate(LocalDate.of(2020, 5, 10))
                .creditorName("Сбербанк")
                .status("ACTIVE")
                .contractReference("LN-2020-001")
                .description("Ипотечный кредит")
                .borrower(borrower1)
                .createdAt(LocalDateTime.now())
                .build());

        long r2 = creditRecordSequence.incrementAndGet();
        creditRecords.put(r2, CreditRecordResponse.builder()
                .id(r2)
                .type("PAYMENT_LATE")
                .amount(new BigDecimal("45000.00"))
                .currency("RUB")
                .eventDate(LocalDate.of(2023, 11, 1))
                .creditorName("Сбербанк")
                .status("OVERDUE")
                .contractReference("LN-2020-001-DELAY")
                .borrower(borrower1)
                .createdAt(LocalDateTime.now())
                .build());

        long r3 = creditRecordSequence.incrementAndGet();
        creditRecords.put(r3, CreditRecordResponse.builder()
                .id(r3)
                .type("CREDIT_INQUIRY")
                .amount(BigDecimal.ZERO)
                .currency("RUB")
                .eventDate(LocalDate.of(2024, 1, 15))
                .creditorName("Тинькофф")
                .status("CLOSED")
                .contractReference("INQ-2024-042")
                .borrower(borrower2)
                .createdAt(LocalDateTime.now())
                .build());
    }
}

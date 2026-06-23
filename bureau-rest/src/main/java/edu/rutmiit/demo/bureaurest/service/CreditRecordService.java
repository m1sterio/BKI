package edu.rutmiit.demo.bureaurest.service;

import edu.rutmiit.demo.creditapicontract.dto.*;
import edu.rutmiit.demo.creditapicontract.exception.ContractReferenceAlreadyExistsException;
import edu.rutmiit.demo.creditapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.bureaurest.event.CreditRecordEventPublisher;
import edu.rutmiit.demo.bureaurest.storage.InMemoryStorage;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class CreditRecordService {

    private final InMemoryStorage storage;
    private final BorrowerService borrowerService;
    private final CreditRecordEventPublisher eventPublisher;

    public CreditRecordService(InMemoryStorage storage,
                               @Lazy BorrowerService borrowerService,
                               CreditRecordEventPublisher eventPublisher) {
        this.storage = storage;
        this.borrowerService = borrowerService;
        this.eventPublisher = eventPublisher;
    }

    public CreditRecordResponse findById(Long id) {
        return Optional.ofNullable(storage.creditRecords.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("CreditRecord", id));
    }

    public PagedResponse<CreditRecordResponse> findAll(Long borrowerId, String type, String status,
                                                       String creditorSearch, int page, int size) {
        Stream<CreditRecordResponse> stream = storage.creditRecords.values().stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()));

        if (borrowerId != null) {
            stream = stream.filter(r -> r.getBorrower() != null && r.getBorrower().getId().equals(borrowerId));
        }
        if (type != null && !type.isBlank()) {
            stream = stream.filter(r -> type.equalsIgnoreCase(r.getType()));
        }
        if (status != null && !status.isBlank()) {
            stream = stream.filter(r -> status.equalsIgnoreCase(r.getStatus()));
        }
        if (creditorSearch != null && !creditorSearch.isBlank()) {
            String q = creditorSearch.toLowerCase();
            stream = stream.filter(r -> r.getCreditorName() != null && r.getCreditorName().toLowerCase().contains(q));
        }

        List<CreditRecordResponse> all = stream.toList();
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<CreditRecordResponse> content = (from >= totalElements) ? List.of() : all.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public CreditRecordResponse create(CreditRecordRequest request) {
        validateContractReference(request.contractReference(), null);
        BorrowerResponse borrower = borrowerService.findById(request.borrowerId());

        long id = storage.creditRecordSequence.incrementAndGet();
        CreditRecordResponse record = CreditRecordResponse.builder()
                .id(id)
                .type(request.type())
                .amount(request.amount())
                .currency(request.currency())
                .eventDate(request.eventDate())
                .creditorName(request.creditorName())
                .status(request.status())
                .contractReference(request.contractReference())
                .description(request.description())
                .borrower(borrower)
                .createdAt(LocalDateTime.now())
                .build();
        storage.creditRecords.put(id, record);
        incrementBorrowerRecordsCount(borrower.getId());
        eventPublisher.publishCreated(record);
        return record;
    }

    public CreditRecordResponse update(Long id, UpdateCreditRecordRequest request) {
        CreditRecordResponse existing = findById(id);
        validateContractReference(request.contractReference(), id);

        CreditRecordResponse updated = CreditRecordResponse.builder()
                .id(id)
                .type(request.type())
                .amount(request.amount())
                .currency(request.currency())
                .eventDate(request.eventDate())
                .creditorName(request.creditorName())
                .status(request.status())
                .contractReference(request.contractReference())
                .description(request.description())
                .borrower(existing.getBorrower())
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        storage.creditRecords.put(id, updated);
        eventPublisher.publishUpdated(updated);
        return updated;
    }

    public CreditRecordResponse patch(Long id, PatchCreditRecordRequest request) {
        CreditRecordResponse existing = findById(id);
        if (request.contractReference() != null && !request.contractReference().equalsIgnoreCase(existing.getContractReference())) {
            validateContractReference(request.contractReference(), id);
        }

        CreditRecordResponse updated = CreditRecordResponse.builder()
                .id(id)
                .type(request.type() != null ? request.type() : existing.getType())
                .amount(request.amount() != null ? request.amount() : existing.getAmount())
                .currency(request.currency() != null ? request.currency() : existing.getCurrency())
                .eventDate(request.eventDate() != null ? request.eventDate() : existing.getEventDate())
                .creditorName(request.creditorName() != null ? request.creditorName() : existing.getCreditorName())
                .status(request.status() != null ? request.status() : existing.getStatus())
                .contractReference(request.contractReference() != null ? request.contractReference() : existing.getContractReference())
                .description(request.description() != null ? request.description() : existing.getDescription())
                .borrower(existing.getBorrower())
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        storage.creditRecords.put(id, updated);
        eventPublisher.publishUpdated(updated);
        return updated;
    }

    public void delete(Long id) {
        CreditRecordResponse record = findById(id);
        storage.creditRecords.remove(id);
        if (record.getBorrower() != null) {
            decrementBorrowerRecordsCount(record.getBorrower().getId());
        }
        eventPublisher.publishDeleted(id, record.getContractReference());
    }

    public void deleteByBorrowerId(Long borrowerId) {
        List<Long> toDelete = storage.creditRecords.values().stream()
                .filter(r -> r.getBorrower() != null && r.getBorrower().getId().equals(borrowerId))
                .map(CreditRecordResponse::getId)
                .toList();
        toDelete.forEach(storage.creditRecords::remove);
    }

    private void validateContractReference(String contractReference, Long currentId) {
        storage.creditRecords.values().stream()
                .filter(r -> r.getContractReference().equalsIgnoreCase(contractReference))
                .filter(r -> !r.getId().equals(currentId))
                .findAny()
                .ifPresent(r -> { throw new ContractReferenceAlreadyExistsException(contractReference); });
    }

    private void incrementBorrowerRecordsCount(Long borrowerId) {
        BorrowerResponse b = storage.borrowers.get(borrowerId);
        if (b != null) {
            storage.borrowers.put(borrowerId, b.toBuilder().recordsCount(b.getRecordsCount() + 1).build());
        }
    }

    private void decrementBorrowerRecordsCount(Long borrowerId) {
        BorrowerResponse b = storage.borrowers.get(borrowerId);
        if (b != null && b.getRecordsCount() > 0) {
            storage.borrowers.put(borrowerId, b.toBuilder().recordsCount(b.getRecordsCount() - 1).build());
        }
    }
}

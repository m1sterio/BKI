package edu.rutmiit.demo.bureaurest.service;

import edu.rutmiit.demo.creditapicontract.dto.*;
import edu.rutmiit.demo.creditapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.bureaurest.event.BorrowerEventPublisher;
import edu.rutmiit.demo.bureaurest.storage.InMemoryStorage;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class BorrowerService {

    private final InMemoryStorage storage;
    private final CreditRecordService creditRecordService;
    private final BorrowerEventPublisher eventPublisher;

    public BorrowerService(InMemoryStorage storage,
                           @Lazy CreditRecordService creditRecordService,
                           BorrowerEventPublisher eventPublisher) {
        this.storage = storage;
        this.creditRecordService = creditRecordService;
        this.eventPublisher = eventPublisher;
    }

    public PagedResponse<BorrowerResponse> findAll(int page, int size) {
        List<BorrowerResponse> all = storage.borrowers.values().stream()
                .sorted(Comparator.comparingLong(BorrowerResponse::getId))
                .toList();
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<BorrowerResponse> content = (from >= totalElements) ? List.of() : all.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public BorrowerResponse findById(Long id) {
        return Optional.ofNullable(storage.borrowers.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Borrower", id));
    }

    public BorrowerResponse create(BorrowerRequest request) {
        long id = storage.borrowerSequence.incrementAndGet();
        BorrowerResponse borrower = BorrowerResponse.builder()
                .id(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .middleName(request.middleName())
                .fullName(buildFullName(request))
                .birthDate(request.birthDate())
                .region(request.region())
                .externalId(request.externalId())
                .recordsCount(0)
                .build();
        storage.borrowers.put(id, borrower);
        eventPublisher.publishCreated(borrower);
        return borrower;
    }

    public BorrowerResponse update(Long id, BorrowerRequest request) {
        findById(id);
        BorrowerResponse updated = BorrowerResponse.builder()
                .id(id)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .middleName(request.middleName())
                .fullName(buildFullName(request))
                .birthDate(request.birthDate())
                .region(request.region())
                .externalId(request.externalId())
                .recordsCount(findById(id).getRecordsCount())
                .build();
        storage.borrowers.put(id, updated);
        return updated;
    }

    public BorrowerResponse patch(Long id, PatchBorrowerRequest request) {
        BorrowerResponse existing = findById(id);
        String firstName = request.firstName() != null ? request.firstName() : existing.getFirstName();
        String lastName = request.lastName() != null ? request.lastName() : existing.getLastName();
        String middleName = request.middleName() != null ? request.middleName() : existing.getMiddleName();
        BorrowerResponse updated = BorrowerResponse.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .middleName(middleName)
                .fullName(buildFullName(firstName, lastName, middleName))
                .birthDate(request.birthDate() != null ? request.birthDate() : existing.getBirthDate())
                .region(request.region() != null ? request.region() : existing.getRegion())
                .externalId(request.externalId() != null ? request.externalId() : existing.getExternalId())
                .recordsCount(existing.getRecordsCount())
                .build();
        storage.borrowers.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        BorrowerResponse borrower = findById(id);
        int recordsCount = (int) storage.creditRecords.values().stream()
                .filter(r -> r.getBorrower() != null && r.getBorrower().getId().equals(id))
                .count();
        creditRecordService.deleteByBorrowerId(id);
        storage.borrowers.remove(id);
        eventPublisher.publishDeleted(borrower, recordsCount);
    }

    private static String buildFullName(BorrowerRequest request) {
        return buildFullName(request.firstName(), request.lastName(), request.middleName());
    }

    private static String buildFullName(String firstName, String lastName, String middleName) {
        if (middleName != null && !middleName.isBlank()) {
            return lastName + " " + firstName + " " + middleName;
        }
        return lastName + " " + firstName;
    }
}

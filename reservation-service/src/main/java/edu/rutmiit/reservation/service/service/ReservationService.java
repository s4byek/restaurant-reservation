package edu.rutmiit.reservation.service.service;

import edu.rutmiit.reservation.apicontract.dto.*;
import edu.rutmiit.reservation.apicontract.exception.ResourceNotFoundException;
import edu.rutmiit.reservation.apicontract.exception.ReservationRuleViolationException;
import edu.rutmiit.reservation.service.event.ReservationEventPublisher;
import edu.rutmiit.reservation.service.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;


@Service
public class ReservationService {

    private final InMemoryStorage storage;
    private final TableService tableService;
    private final DepositService depositService;
    private final ReservationRules rules;
    private final ReservationEventPublisher eventPublisher;

    public ReservationService(InMemoryStorage storage,
                              TableService tableService,
                              DepositService depositService,
                              ReservationRules rules,
                              ReservationEventPublisher eventPublisher) {
        this.storage = storage;
        this.tableService = tableService;
        this.depositService = depositService;
        this.rules = rules;
        this.eventPublisher = eventPublisher;
    }

    public ReservationResponse findById(Long id) {
        return Optional.ofNullable(storage.reservations.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    public PagedResponse<ReservationResponse> findAll(ReservationStatus status, int page, int size) {
        Stream<ReservationResponse> stream = storage.reservations.values().stream()
                .sorted(Comparator.comparingLong(ReservationResponse::getId));
        if (status != null) {
            stream = stream.filter(r -> status.equals(r.getStatus()));
        }
        return page(stream.toList(), page, size);
    }

    public ReservationResponse create(ReservationRequest request) {
        rules.validateInterval(request.startTime(), request.endTime());

        RestaurantTableResponse table = tableService.chooseBestTable(
                request.startTime(),
                request.endTime(),
                request.guestsCount(),
                request.hallType(),
                request.nearWindow()
        );
        DepositBreakdownResponse breakdown = depositService.calculate(
                request.guestsCount(),
                request.startTime(),
                request.endTime(),
                table.getHallType(),
                table.getNearWindow()
        );

        long id = storage.reservationSequence.incrementAndGet();
        ReservationResponse reservation = ReservationResponse.builder()
                .id(id)
                .table(table)
                .guestName(request.guestName())
                .phone(request.phone())
                .email(request.email())
                .guestsCount(request.guestsCount())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(ReservationStatus.PAYMENT_PENDING)
                .depositAmount(breakdown.getRoundedAmount())
                .depositBreakdown(breakdown)
                .createdAt(LocalDateTime.now())
                .build();

        storage.reservations.put(id, reservation);
        eventPublisher.publishCreated(reservation);
        return reservation;
    }

    public ReservationResponse update(Long id, UpdateReservationRequest request) {
        ReservationResponse existing = findById(id);
        if (existing.getStatus() == ReservationStatus.CANCELLED) {
            throw new ReservationRuleViolationException("Cancelled reservation cannot be updated");
        }

        rules.validateInterval(request.startTime(), request.endTime());

        RestaurantTableResponse table = tableService.chooseBestTableExcludingReservation(
                id,
                request.startTime(),
                request.endTime(),
                request.guestsCount(),
                request.hallType(),
                request.nearWindow()
        );
        DepositBreakdownResponse breakdown = depositService.calculateExcludingReservation(
                request.guestsCount(),
                request.startTime(),
                request.endTime(),
                table.getHallType(),
                table.getNearWindow(),
                id
        );

        ReservationResponse updated = ReservationResponse.builder()
                .id(id)
                .table(table)
                .guestName(request.guestName())
                .phone(request.phone())
                .email(request.email())
                .guestsCount(request.guestsCount())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(ReservationStatus.PAYMENT_PENDING)
                .depositAmount(breakdown.getRoundedAmount())
                .depositBreakdown(breakdown)
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        storage.reservations.put(id, updated);
        return updated;
    }

    public ReservationResponse patch(Long id, PatchReservationRequest request) {
        ReservationResponse existing = findById(id);
        if (existing.getStatus() == ReservationStatus.CANCELLED) {
            throw new ReservationRuleViolationException("Cancelled reservation cannot be updated");
        }

        String guestName = request.guestName() != null ? request.guestName() : existing.getGuestName();
        String phone = request.phone() != null ? request.phone() : existing.getPhone();
        String email = request.email() != null ? request.email() : existing.getEmail();
        int guestsCount = request.guestsCount() != null ? request.guestsCount() : existing.getGuestsCount();
        LocalDateTime startTime = request.startTime() != null ? request.startTime() : existing.getStartTime();
        LocalDateTime endTime = request.endTime() != null ? request.endTime() : existing.getEndTime();
        HallType hallType = request.hallType() != null ? request.hallType() : existing.getTable().getHallType();
        Boolean nearWindow = request.nearWindow() != null ? request.nearWindow() : existing.getTable().getNearWindow();

        rules.validateInterval(startTime, endTime);

        // После изменения параметров снова подбираем подходящий свободный стол.
        RestaurantTableResponse table = tableService.chooseBestTableExcludingReservation(
                id,
                startTime,
                endTime,
                guestsCount,
                hallType,
                nearWindow
        );
        DepositBreakdownResponse breakdown = depositService.calculateExcludingReservation(
                guestsCount,
                startTime,
                endTime,
                table.getHallType(),
                table.getNearWindow(),
                id
        );

        ReservationResponse updated = ReservationResponse.builder()
                .id(id)
                .table(table)
                .guestName(guestName)
                .phone(phone)
                .email(email)
                .guestsCount(guestsCount)
                .startTime(startTime)
                .endTime(endTime)
                .status(ReservationStatus.PAYMENT_PENDING)
                .depositAmount(breakdown.getRoundedAmount())
                .depositBreakdown(breakdown)
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
        storage.reservations.put(id, updated);
        return updated;
    }

    public ReservationResponse pay(Long id) {
        ReservationResponse existing = findById(id);
        if (existing.getStatus() == ReservationStatus.CANCELLED) {
            throw new ReservationRuleViolationException("Cancelled reservation cannot be paid");
        }
        ReservationResponse paid = rebuildWithStatus(existing, ReservationStatus.CONFIRMED);
        storage.reservations.put(id, paid);
        eventPublisher.publishPaid(paid);
        return paid;
    }

    public ReservationResponse cancel(Long id) {
        ReservationResponse existing = findById(id);
        ReservationResponse cancelled = rebuildWithStatus(existing, ReservationStatus.CANCELLED);
        storage.reservations.put(id, cancelled);
        eventPublisher.publishCancelled(cancelled);
        return cancelled;
    }

    private ReservationResponse rebuildWithStatus(ReservationResponse existing, ReservationStatus status) {
        return ReservationResponse.builder()
                .id(existing.getId())
                .table(existing.getTable())
                .guestName(existing.getGuestName())
                .phone(existing.getPhone())
                .email(existing.getEmail())
                .guestsCount(existing.getGuestsCount())
                .startTime(existing.getStartTime())
                .endTime(existing.getEndTime())
                .status(status)
                .depositAmount(existing.getDepositAmount())
                .depositBreakdown(existing.getDepositBreakdown())
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private <T> PagedResponse<T> page(List<T> all, int page, int size) {
        int totalElements = all.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<T> content = (from >= totalElements) ? List.of() : all.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }
}

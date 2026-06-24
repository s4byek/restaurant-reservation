package edu.rutmiit.reservation.service.service;

import edu.rutmiit.reservation.apicontract.dto.*;
import edu.rutmiit.reservation.apicontract.exception.NoAvailableTableException;
import edu.rutmiit.reservation.apicontract.exception.ResourceNotFoundException;
import edu.rutmiit.reservation.service.storage.InMemoryStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;


@Service
public class TableService {

    private final InMemoryStorage storage;
    private final ReservationRules rules;

    public TableService(InMemoryStorage storage, ReservationRules rules) {
        this.storage = storage;
        this.rules = rules;
    }

    public RestaurantTableResponse findById(Long id) {
        return Optional.ofNullable(storage.tables.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Table", id));
    }

    public PagedResponse<RestaurantTableResponse> findAll(HallType hallType, Boolean nearWindow, int page, int size) {
        Stream<RestaurantTableResponse> stream = storage.tables.values().stream()
                .filter(t -> Boolean.TRUE.equals(t.getActive()))
                .sorted(Comparator.comparingInt(RestaurantTableResponse::getCapacity)
                        .thenComparing(RestaurantTableResponse::getNumber));

        if (hallType != null) {
            stream = stream.filter(t -> hallType.equals(t.getHallType()));
        }
        if (nearWindow != null) {
            stream = stream.filter(t -> nearWindow.equals(t.getNearWindow()));
        }

        return page(stream.toList(), page, size);
    }

    public PagedResponse<RestaurantTableResponse> findAvailable(LocalDateTime startTime, LocalDateTime endTime,
                                                                int guestsCount, HallType hallType,
                                                                Boolean nearWindow, int page, int size) {
        rules.validateInterval(startTime, endTime);
        List<RestaurantTableResponse> available = findAvailableList(startTime, endTime, guestsCount, hallType, nearWindow);
        return page(available, page, size);
    }

    
    public RestaurantTableResponse chooseBestTable(LocalDateTime startTime, LocalDateTime endTime,
                                                   int guestsCount, HallType hallType, Boolean nearWindow) {
        return findAvailableList(startTime, endTime, guestsCount, hallType, nearWindow).stream()
                .findFirst()
                .orElseThrow(NoAvailableTableException::new);
    }

    
    public RestaurantTableResponse chooseBestTableExcludingReservation(Long reservationId, LocalDateTime startTime,
                                                                       LocalDateTime endTime, int guestsCount,
                                                                       HallType hallType, Boolean nearWindow) {
        return findAvailableList(startTime, endTime, guestsCount, hallType, nearWindow, reservationId).stream()
                .findFirst()
                .orElseThrow(NoAvailableTableException::new);
    }

    public boolean overlaps(ReservationResponse reservation, LocalDateTime startTime, LocalDateTime endTime) {
        return reservation.getStatus() != ReservationStatus.CANCELLED
                && reservation.getStartTime().isBefore(endTime)
                && startTime.isBefore(reservation.getEndTime());
    }

    public int countActiveTables() {
        return (int) storage.tables.values().stream()
                .filter(t -> Boolean.TRUE.equals(t.getActive()))
                .count();
    }

    public int countOccupiedTables(LocalDateTime startTime, LocalDateTime endTime) {
        return (int) storage.reservations.values().stream()
                .filter(r -> overlaps(r, startTime, endTime))
                .map(r -> r.getTable().getId())
                .distinct()
                .count();
    }

    public int countOccupiedTablesExcludingReservation(LocalDateTime startTime, LocalDateTime endTime, Long reservationId) {
        return (int) storage.reservations.values().stream()
                .filter(r -> !r.getId().equals(reservationId))
                .filter(r -> overlaps(r, startTime, endTime))
                .map(r -> r.getTable().getId())
                .distinct()
                .count();
    }

    private List<RestaurantTableResponse> findAvailableList(LocalDateTime startTime, LocalDateTime endTime,
                                                            int guestsCount, HallType hallType, Boolean nearWindow) {
        return findAvailableList(startTime, endTime, guestsCount, hallType, nearWindow, null);
    }

    private List<RestaurantTableResponse> findAvailableList(LocalDateTime startTime, LocalDateTime endTime,
                                                            int guestsCount, HallType hallType, Boolean nearWindow,
                                                            Long excludedReservationId) {
        return storage.tables.values().stream()
                .filter(t -> Boolean.TRUE.equals(t.getActive()))
                .filter(t -> t.getCapacity() >= guestsCount)
                .filter(t -> hallType == null || hallType.equals(t.getHallType()))
                .filter(t -> nearWindow == null || nearWindow.equals(t.getNearWindow()))
                .filter(t -> isTableFree(t.getId(), startTime, endTime, excludedReservationId))
                .sorted(Comparator.comparingInt(RestaurantTableResponse::getCapacity)
                        .thenComparing(RestaurantTableResponse::getNumber))
                .toList();
    }

    private boolean isTableFree(Long tableId, LocalDateTime startTime, LocalDateTime endTime,
                                Long excludedReservationId) {
        return storage.reservations.values().stream()
                .filter(r -> r.getTable() != null && tableId.equals(r.getTable().getId()))
                .filter(r -> excludedReservationId == null || !r.getId().equals(excludedReservationId))
                .noneMatch(r -> overlaps(r, startTime, endTime));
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

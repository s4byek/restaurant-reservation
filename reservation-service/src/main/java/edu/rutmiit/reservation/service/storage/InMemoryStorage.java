package edu.rutmiit.reservation.service.storage;

import edu.rutmiit.reservation.apicontract.dto.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {

    public final Map<Long, RestaurantTableResponse> tables = new ConcurrentHashMap<>();
    public final Map<Long, ReservationResponse> reservations = new ConcurrentHashMap<>();

    public final AtomicLong tableSequence = new AtomicLong(0);
    public final AtomicLong reservationSequence = new AtomicLong(0);

    
    @PostConstruct
    public void init() {
        addTable("M-01", HallType.MAIN, 2, true);
        addTable("M-02", HallType.MAIN, 2, true);
        addTable("M-03", HallType.MAIN, 2, false);
        addTable("M-04", HallType.MAIN, 2, false);
        addTable("M-05", HallType.MAIN, 4, true);
        addTable("M-06", HallType.MAIN, 4, true);
        addTable("M-07", HallType.MAIN, 4, false);
        addTable("M-08", HallType.MAIN, 4, false);
        addTable("M-09", HallType.MAIN, 6, false);
        addTable("M-10", HallType.MAIN, 6, true);
        addTable("M-11", HallType.MAIN, 8, false);
        addTable("M-12", HallType.MAIN, 10, false);

        addTable("V-01", HallType.VIP, 4, true);
        addTable("V-02", HallType.VIP, 6, true);
        addTable("V-03", HallType.VIP, 8, false);
        addTable("V-04", HallType.VIP, 12, false);

        // Начальные брони нужны, чтобы занятость была видна сразу после запуска.
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).withSecond(0).withNano(0);
        seedReservation(1L, "Test Guest 1", "+70000000001", "guest1@example.com", 2,
                tomorrow, tomorrow.plusHours(1));
        seedReservation(5L, "Test Guest 2", "+70000000002", "guest2@example.com", 4,
                tomorrow, tomorrow.plusHours(2));
    }

    private void addTable(String number, HallType hallType, int capacity, boolean nearWindow) {
        long id = tableSequence.incrementAndGet();
        tables.put(id, RestaurantTableResponse.builder()
                .id(id)
                .number(number)
                .hallType(hallType)
                .capacity(capacity)
                .nearWindow(nearWindow)
                .active(true)
                .build());
    }

    private void seedReservation(Long tableId, String guestName, String phone, String email, int guestsCount,
                                 LocalDateTime startTime, LocalDateTime endTime) {
        RestaurantTableResponse table = tables.get(tableId);
        long id = reservationSequence.incrementAndGet();
        DepositBreakdownResponse breakdown = DepositBreakdownResponse.builder()
                .baseDeposit(1000)
                .dayMultiplier(1.0)
                .occupancyMultiplier(1.0)
                .durationMultiplier(1.0)
                .placementMultiplier(1.0)
                .guestMultiplier(guestsCount >= 3 ? guestsCount : 1)
                .finalMultiplier(guestsCount >= 3 ? guestsCount : 1)
                .occupiedTables(0)
                .totalTables(tables.size())
                .occupancyPercent(0)
                .rawAmount(guestsCount >= 3 ? 1000 * guestsCount : 1000)
                .roundedAmount(guestsCount >= 3 ? 1000 * guestsCount : 1000)
                .explanation("Seed reservation for demo data")
                .build();

        reservations.put(id, ReservationResponse.builder()
                .id(id)
                .table(table)
                .guestName(guestName)
                .phone(phone)
                .email(email)
                .guestsCount(guestsCount)
                .startTime(startTime)
                .endTime(endTime)
                .status(ReservationStatus.CONFIRMED)
                .depositAmount(breakdown.getRoundedAmount())
                .depositBreakdown(breakdown)
                .createdAt(LocalDateTime.now())
                .build());
    }
}

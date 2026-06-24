package edu.rutmiit.reservation.service.service;

import edu.rutmiit.reservation.apicontract.dto.*;
import edu.rutmiit.reservation.service.event.DepositEventPublisher;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;


@Service
public class DepositService {

    private static final int BASE_DEPOSIT = 1000;

    private final TableService tableService;
    private final ReservationRules rules;
    private final DepositEventPublisher eventPublisher;

    public DepositService(TableService tableService, ReservationRules rules, DepositEventPublisher eventPublisher) {
        this.tableService = tableService;
        this.rules = rules;
        this.eventPublisher = eventPublisher;
    }

    public DepositBreakdownResponse calculate(DepositCalculationRequest request) {
        DepositBreakdownResponse breakdown = calculate(
                request.guestsCount(),
                request.startTime(),
                request.endTime(),
                request.hallType(),
                request.nearWindow()
        );
        eventPublisher.publishCalculated(request, breakdown);
        return breakdown;
    }

    public DepositBreakdownResponse calculate(int guestsCount, LocalDateTime startTime, LocalDateTime endTime,
                                              HallType hallType, Boolean nearWindow) {
        return calculate(guestsCount, startTime, endTime, hallType, nearWindow, null);
    }

    public DepositBreakdownResponse calculateExcludingReservation(int guestsCount, LocalDateTime startTime,
                                                                  LocalDateTime endTime, HallType hallType,
                                                                  Boolean nearWindow, Long reservationId) {
        return calculate(guestsCount, startTime, endTime, hallType, nearWindow, reservationId);
    }

    private DepositBreakdownResponse calculate(int guestsCount, LocalDateTime startTime, LocalDateTime endTime,
                                               HallType hallType, Boolean nearWindow, Long excludedReservationId) {
        rules.validateInterval(startTime, endTime);

        HallType effectiveHallType = hallType != null ? hallType : HallType.MAIN;
        boolean effectiveNearWindow = Boolean.TRUE.equals(nearWindow);

        double dayMultiplier = isWeekend(startTime) ? 1.5 : 1.0;

        int totalTables = tableService.countActiveTables();
        int occupiedTables = excludedReservationId == null
                ? tableService.countOccupiedTables(startTime, endTime)
                : tableService.countOccupiedTablesExcludingReservation(startTime, endTime, excludedReservationId);
        double occupancyPercent = totalTables == 0 ? 0.0 : ((double) occupiedTables / totalTables) * 100.0;
        double occupancyMultiplier = occupancyMultiplier(occupancyPercent);

        double durationMultiplier = durationMultiplier(startTime, endTime);
        double placementMultiplier = placementMultiplier(effectiveHallType, effectiveNearWindow);
        double guestMultiplier = guestsCount >= 3 ? guestsCount : 1.0;

        double finalMultiplier = dayMultiplier
                * occupancyMultiplier
                * durationMultiplier
                * placementMultiplier
                * guestMultiplier;

        int rawAmount = (int) Math.ceil(BASE_DEPOSIT * finalMultiplier);
        int roundedAmount = roundUpToHundreds(rawAmount);

        return DepositBreakdownResponse.builder()
                .baseDeposit(BASE_DEPOSIT)
                .dayMultiplier(dayMultiplier)
                .occupancyMultiplier(occupancyMultiplier)
                .durationMultiplier(durationMultiplier)
                .placementMultiplier(placementMultiplier)
                .guestMultiplier(guestMultiplier)
                .finalMultiplier(finalMultiplier)
                .occupiedTables(occupiedTables)
                .totalTables(totalTables)
                .occupancyPercent(occupancyPercent)
                .rawAmount(rawAmount)
                .roundedAmount(roundedAmount)
                .explanation(buildExplanation(dayMultiplier, occupancyMultiplier, durationMultiplier,
                        placementMultiplier, guestMultiplier, rawAmount, roundedAmount))
                .build();
    }

    private boolean isWeekend(LocalDateTime startTime) {
        DayOfWeek day = startTime.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    private double occupancyMultiplier(double occupancyPercent) {
        if (occupancyPercent >= 90.0) {
            return 2.0;
        }
        if (occupancyPercent >= 80.0) {
            return 1.5;
        }
        if (occupancyPercent >= 70.0) {
            return 1.25;
        }
        return 1.0;
    }

    // После первого часа каждый начатый дополнительный час увеличивает коэффициент.
    private double durationMultiplier(LocalDateTime startTime, LocalDateTime endTime) {
        long minutes = Duration.between(startTime, endTime).toMinutes();
        if (minutes <= 60) {
            return 1.0;
        }
        long minutesOverFirstHour = minutes - 60;
        long extraHours = (long) Math.ceil(minutesOverFirstHour / 60.0);
        return Math.pow(1.2, extraHours);
    }

    private double placementMultiplier(HallType hallType, boolean nearWindow) {
        if (hallType == HallType.VIP) {
            return 3.0;
        }
        if (nearWindow) {
            return 1.25;
        }
        return 1.0;
    }

    private int roundUpToHundreds(int amount) {
        return ((amount + 99) / 100) * 100;
    }

    private String buildExplanation(double day, double occupancy, double duration,
                                    double placement, double guests, int raw, int rounded) {
        return "Deposit = ceilToHundreds(1000 * day=" + day
                + " * occupancy=" + occupancy
                + " * duration=" + duration
                + " * placement=" + placement
                + " * guests=" + guests
                + ") = raw " + raw + ", rounded " + rounded;
    }
}

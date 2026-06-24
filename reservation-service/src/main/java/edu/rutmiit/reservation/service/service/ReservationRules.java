package edu.rutmiit.reservation.service.service;

import edu.rutmiit.reservation.apicontract.exception.ReservationRuleViolationException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;


@Component
public class ReservationRules {

    
    public void validateInterval(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new ReservationRuleViolationException("Reservation startTime and endTime are required");
        }
        if (!endTime.isAfter(startTime)) {
            throw new ReservationRuleViolationException("Reservation endTime must be after startTime");
        }
        long minutes = Duration.between(startTime, endTime).toMinutes();
        if (minutes < 30) {
            throw new ReservationRuleViolationException("Minimum reservation duration is 30 minutes");
        }
        if (!isHalfHourAligned(startTime) || !isHalfHourAligned(endTime)) {
            throw new ReservationRuleViolationException("Reservation time must be aligned to 30-minute steps");
        }
    }

    private boolean isHalfHourAligned(LocalDateTime time) {
        return time.getSecond() == 0
                && time.getNano() == 0
                && (time.getMinute() == 0 || time.getMinute() == 30);
    }
}

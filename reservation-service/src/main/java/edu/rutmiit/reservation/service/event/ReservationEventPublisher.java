package edu.rutmiit.reservation.service.event;

import edu.rutmiit.reservation.apicontract.dto.ReservationResponse;
import edu.rutmiit.reservation.events.EventEnvelope;
import edu.rutmiit.reservation.events.ReservationEvent;
import edu.rutmiit.reservation.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;


@Component
public class ReservationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ReservationEventPublisher.class);
    private static final String SOURCE = "reservation-service";

    private final RabbitTemplate rabbitTemplate;

    public ReservationEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(ReservationResponse reservation) {
        var event = new ReservationEvent.Created(
                reservation.getId(),
                reservation.getTable().getId(),
                reservation.getTable().getNumber(),
                reservation.getGuestName(),
                reservation.getPhone(),
                reservation.getEmail(),
                reservation.getGuestsCount(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getDepositAmount(),
                reservation.getTable().getHallType().name(),
                Boolean.TRUE.equals(reservation.getTable().getNearWindow()),
                reservation.getDepositBreakdown() != null
                        ? reservation.getDepositBreakdown().getOccupancyPercent()
                        : 0.0
        );
        send(RoutingKeys.RESERVATION_CREATED, event);
    }

    public void publishPaid(ReservationResponse reservation) {
        var event = new ReservationEvent.Paid(
                reservation.getId(),
                reservation.getDepositAmount()
        );
        send(RoutingKeys.RESERVATION_PAID, event);
    }

    public void publishCancelled(ReservationResponse reservation) {
        var event = new ReservationEvent.Cancelled(
                reservation.getId(),
                reservation.getGuestName(),
                reservation.getStartTime()
        );
        send(RoutingKeys.RESERVATION_CANCELLED, event);
    }

    private void send(String routingKey, ReservationEvent event) {
        try {
            EventEnvelope<ReservationEvent> envelope = EventEnvelope.wrap(event, SOURCE, routingKey);
            rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, envelope);
            log.info("Reservation event sent: {} [eventId={}]", routingKey, envelope.metadata().eventId());
        } catch (Exception e) {
            log.error("Failed to send reservation event {}: {}", routingKey, e.getMessage());
        }
    }
}

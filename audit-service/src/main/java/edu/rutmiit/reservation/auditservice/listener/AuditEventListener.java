package edu.rutmiit.reservation.auditservice.listener;

import edu.rutmiit.reservation.auditservice.config.RabbitMQConfig;
import edu.rutmiit.reservation.auditservice.model.AuditEntry;
import edu.rutmiit.reservation.auditservice.storage.AuditStorage;
import edu.rutmiit.reservation.events.DepositEvent;
import edu.rutmiit.reservation.events.EventMetadata;
import edu.rutmiit.reservation.events.ReservationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;


@Component
public class AuditEventListener {

    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);

    private final AuditStorage auditStorage;
    private final JsonMapper jsonMapper;

    public AuditEventListener(AuditStorage auditStorage, JsonMapper jsonMapper) {
        this.auditStorage = auditStorage;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.AUDIT_QUEUE, messageConverter = "")
    public void handleEvent(Message message) {
        try {
            JsonNode root = jsonMapper.readTree(message.getBody());
            EventMetadata metadata = jsonMapper.treeToValue(root.get("metadata"), EventMetadata.class);

            if (auditStorage.isDuplicate(metadata.eventId())) {
                log.warn("Duplicate event skipped: eventId={}", metadata.eventId());
                return;
            }

            String description = buildDescription(metadata.eventType(), root.get("payload"));
            AuditEntry entry = auditStorage.save(new AuditEntry(
                    0,
                    metadata.eventId(),
                    metadata.eventType(),
                    metadata.source(),
                    metadata.timestamp(),
                    Instant.now(),
                    description
            ));

            log.info("[AUDIT #{}] {} | {}", entry.sequenceNumber(), metadata.eventType(), description);
        } catch (Exception e) {
            log.error("Failed to process event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process event", e);
        }
    }

    private String buildDescription(String eventType, JsonNode payloadNode) throws Exception {
        return switch (eventType) {
            case "reservation.created" -> {
                ReservationEvent.Created e = jsonMapper.treeToValue(payloadNode, ReservationEvent.Created.class);
                yield String.format("Reservation #%d created for %s, table %s, guests=%d, deposit=%d",
                        e.reservationId(), e.guestName(), e.tableNumber(), e.guestsCount(), e.depositAmount());
            }
            case "reservation.paid" -> {
                ReservationEvent.Paid e = jsonMapper.treeToValue(payloadNode, ReservationEvent.Paid.class);
                yield String.format("Reservation #%d paid, deposit=%d", e.reservationId(), e.depositAmount());
            }
            case "reservation.enriched" -> {
                ReservationEvent.Enriched e = jsonMapper.treeToValue(payloadNode, ReservationEvent.Enriched.class);
                yield String.format("Reservation #%d enriched: load=%s, deposit=%s, duration=%s, priority=%.1f, recommendation=%s",
                        e.reservationId(), e.loadLevel(), e.depositCategory(), e.durationCategory(),
                        e.priorityScore(), e.recommendation());
            }
            case "reservation.cancelled" -> {
                ReservationEvent.Cancelled e = jsonMapper.treeToValue(payloadNode, ReservationEvent.Cancelled.class);
                yield String.format("Reservation #%d cancelled for %s at %s",
                        e.reservationId(), e.guestName(), e.startTime());
            }
            case "deposit.calculated" -> {
                DepositEvent.Calculated e = jsonMapper.treeToValue(payloadNode, DepositEvent.Calculated.class);
                yield String.format("Deposit calculated: guests=%d, hall=%s, occupied=%d/%d, multiplier=%.2f, amount=%d",
                        e.guestsCount(), e.hallType(), e.occupiedTables(), e.totalTables(),
                        e.finalMultiplier(), e.depositAmount());
            }
            default -> "Unknown event: " + eventType;
        };
    }
}

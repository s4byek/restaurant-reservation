package edu.rutmiit.reservation.events;


public final class RoutingKeys {

    private RoutingKeys() {
    }

    // Общий topic exchange для всех доменных событий ресторана.
    public static final String EXCHANGE = "restaurant.events";

    // Событие: система рассчитала депозит для возможной или созданной брони.
    public static final String DEPOSIT_CALCULATED = "deposit.calculated";

    // Событие: бронь создана и ожидает оплаты.
    public static final String RESERVATION_CREATED = "reservation.created";
    public static final String RESERVATION_ENRICHED = "reservation.enriched";

    // Событие: пользователь нажал "оплатить", и бронь стала подтвержденной.
    public static final String RESERVATION_PAID = "reservation.paid";

    // Событие: пользователь отменил бронь.
    public static final String RESERVATION_CANCELLED = "reservation.cancelled";

    // Wildcard-паттерны для подписки consumer'ов.
    public static final String ALL_RESERVATION_EVENTS = "reservation.*";
    public static final String ALL_DEPOSIT_EVENTS = "deposit.*";
    public static final String ALL_EVENTS = "#";
}

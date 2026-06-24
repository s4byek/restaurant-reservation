package edu.rutmiit.reservation.apicontract.endpoints;

import edu.rutmiit.reservation.apicontract.config.RestaurantApiContractConfig;
import edu.rutmiit.reservation.apicontract.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST-контракт для бронирований.
 */
@Tag(name = "Reservations", description = "Бронирования столиков")
@RequestMapping(
        value = "/api/reservations",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface ReservationApi {

    @Operation(summary = "Список бронирований", security = @SecurityRequirement(name = RestaurantApiContractConfig.SECURITY_SCHEME_BEARER))
    @GetMapping
    PagedModel<EntityModel<ReservationResponse>> getAllReservations(
            @Parameter(
                    description = "Фильтр по статусу. Если нужны все брони, оставьте поле пустым.",
                    schema = @Schema(allowableValues = {"CREATED", "PAYMENT_PENDING", "CONFIRMED", "CANCELLED", "EXPIRED"})
            )
            @RequestParam(required = false) ReservationStatus status,
            @Parameter(description = "Номер страницы, начинается с 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20")
            @RequestParam(defaultValue = "20") int size
    );

    @Operation(summary = "Получить бронь по ID", security = @SecurityRequirement(name = RestaurantApiContractConfig.SECURITY_SCHEME_BEARER))
    @GetMapping("/{id}")
    EntityModel<ReservationResponse> getReservationById(
            @Parameter(description = "ID бронирования", required = true) @PathVariable Long id
    );

    @Operation(
            summary = "Создать бронь",
            description = "Система сама выбирает самый маленький подходящий свободный стол и рассчитывает депозит."
    )
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<ReservationResponse>> createReservation(@Valid @RequestBody ReservationRequest request);

    @Operation(summary = "Полностью обновить бронь")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<ReservationResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReservationRequest request
    );

    @Operation(
            summary = "Частично обновить бронь (PATCH)",
            description = "Меняет только переданные поля. Остальные значения берутся из существующей брони."
    )
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<ReservationResponse> patchReservation(
            @PathVariable Long id,
            @Valid @RequestBody PatchReservationRequest request
    );

    @Operation(summary = "Имитация оплаты депозита")
    @PostMapping("/{id}/pay")
    EntityModel<ReservationResponse> payReservation(@PathVariable Long id);

    @Operation(summary = "Отменить бронь")
    @PostMapping("/{id}/cancel")
    EntityModel<ReservationResponse> cancelReservation(@PathVariable Long id);
}

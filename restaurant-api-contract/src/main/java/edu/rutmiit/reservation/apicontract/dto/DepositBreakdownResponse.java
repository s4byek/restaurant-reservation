package edu.rutmiit.reservation.apicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;


@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Подробная расшифровка расчета динамического депозита")
public class DepositBreakdownResponse {

    @Schema(description = "Базовый депозит до применения коэффициентов", example = "1000")
    private final int baseDeposit;

    @Schema(description = "Коэффициент выходного дня", example = "1.5")
    private final double dayMultiplier;

    @Schema(description = "Коэффициент загрузки ресторана", example = "1.25")
    private final double occupancyMultiplier;

    @Schema(description = "Коэффициент длительности бронирования", example = "1.2")
    private final double durationMultiplier;

    @Schema(description = "Коэффициент размещения: у окна или VIP-зал", example = "1.25")
    private final double placementMultiplier;

    @Schema(description = "Коэффициент количества гостей", example = "4")
    private final double guestMultiplier;

    @Schema(description = "Итоговый общий множитель", example = "2.25")
    private final double finalMultiplier;

    @Schema(description = "Количество занятых столов в выбранный интервал", example = "7")
    private final int occupiedTables;

    @Schema(description = "Общее количество активных столов", example = "10")
    private final int totalTables;

    @Schema(description = "Процент занятости столов", example = "70.0")
    private final double occupancyPercent;

    @Schema(description = "Сумма до округления", example = "2250")
    private final int rawAmount;

    @Schema(description = "Финальная сумма депозита, округленная вверх до сотен", example = "2300")
    private final int roundedAmount;

    @Schema(description = "Человекочитаемое объяснение расчета")
    private final String explanation;
}

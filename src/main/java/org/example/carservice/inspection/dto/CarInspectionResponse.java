package org.example.carservice.inspection.dto;

import java.time.LocalDateTime;

/**
 * DTO-ответ REST API для диагностического осмотра.
 */
public record CarInspectionResponse(
        Integer id,
        String vin,
        String licensePlate,
        LocalDateTime inspectionDate,
        Integer odometerValue,
        String inspectorFio,
        String generalVerdict
) {
}

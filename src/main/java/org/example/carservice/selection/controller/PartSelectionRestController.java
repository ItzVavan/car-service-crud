package org.example.carservice.selection.controller;

import jakarta.validation.Valid;
import org.example.carservice.selection.dto.InspectionEstimateDto;
import org.example.carservice.selection.dto.PartSelectionForm;
import org.example.carservice.selection.dto.PartSelectionResult;
import org.example.carservice.selection.service.PartSelectionService;
import org.springframework.web.bind.annotation.*;

/**
 * REST API контроллер для автоматизированного подбора запчастей и расчёта сметы ремонта.
 */
@RestController
@RequestMapping("/api/selection")
public class PartSelectionRestController {

    private final PartSelectionService selectionService;

    public PartSelectionRestController(PartSelectionService selectionService) {
        this.selectionService = selectionService;
    }

    /** Подбирает совместимые запчасти и оценивает срочность замены по модели и износу. */
    @PostMapping("/recommend")
    public PartSelectionResult recommend(@Valid @RequestBody PartSelectionForm form) {
        return selectionService.selectParts(form);
    }

    /** Возвращает смету стоимости рекомендованных запчастей по диагностическому осмотру. */
    @GetMapping("/estimate/{inspectionId}")
    public InspectionEstimateDto estimate(@PathVariable("inspectionId") Integer inspectionId) {
        return selectionService.calculateInspectionEstimate(inspectionId);
    }
}

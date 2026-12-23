package org.example.carservice.selection.controller;

import jakarta.validation.Valid;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.inspection.service.CarInspectionService;
import org.example.carservice.model.service.CarModelService;
import org.example.carservice.selection.dto.PartSelectionForm;
import org.example.carservice.selection.model.DefectCondition;
import org.example.carservice.selection.model.DiagnosticMode;
import org.example.carservice.selection.service.PartSelectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

/**
 * Spring MVC контроллер страницы автоматического подбора запчастей и расчёта сметы ремонта.
 */
@Controller
@RequestMapping("/selection")
public class PartSelectionController {

    private final PartSelectionService selectionService;
    private final CarModelService modelService;
    private final PartCategoryService categoryService;
    private final CarInspectionService inspectionService;

    public PartSelectionController(PartSelectionService selectionService,
                                   CarModelService modelService,
                                   PartCategoryService categoryService,
                                   CarInspectionService inspectionService) {
        this.selectionService = selectionService;
        this.modelService = modelService;
        this.categoryService = categoryService;
        this.inspectionService = inspectionService;
    }

    /** Отображает страницу калькулятора подбора и сметы. */
    @GetMapping
    public String page(@RequestParam(name = "inspectionId", required = false) Integer inspectionId,
                       Model model) {
        PartSelectionForm form = new PartSelectionForm();
        form.setDiagnosticMode(DiagnosticMode.LINEAR_WEAR);
        model.addAttribute("form", form);
        if (inspectionId != null) {
            model.addAttribute("selectedInspectionId", inspectionId);
            model.addAttribute("estimate", selectionService.calculateInspectionEstimate(inspectionId));
        }
        return populateCommon(model);
    }

    /** Выполняет подбор совместимых запчастей по параметрам формы. */
    @PostMapping
    public String select(@Valid @ModelAttribute("form") PartSelectionForm form,
                         BindingResult result,
                         Model model) {
        if (!result.hasErrors()) {
            model.addAttribute("selectionResult", selectionService.selectParts(form));
        }
        return populateCommon(model);
    }

    private String populateCommon(Model model) {
        model.addAttribute("activePage", "selection");
        model.addAttribute("models", modelService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("inspections", inspectionService.findAll());
        model.addAttribute("diagnosticModes", DiagnosticMode.values());
        model.addAttribute("defectConditions", DefectCondition.values());
        return "selection/index";
    }
}

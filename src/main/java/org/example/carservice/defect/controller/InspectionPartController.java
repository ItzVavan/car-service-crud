package org.example.carservice.defect.controller;

import jakarta.validation.Valid;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.defect.dto.InspectionPartForm;
import org.example.carservice.defect.entity.InspectionPart;
import org.example.carservice.defect.service.InspectionPartService;
import org.example.carservice.inspection.service.CarInspectionService;
import org.example.carservice.part.service.PartService;
import org.example.carservice.selection.model.DefectCondition;
import org.example.carservice.selection.model.DiagnosticMode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code inspection_parts}.
 */
@Controller
@RequestMapping("/inspection-parts")
public class InspectionPartController {

    private static final List<String> URGENCY_OPTIONS = List.of("Авто", "Норма", "Плановая", "Критическая");

    private final InspectionPartService service;
    private final CarInspectionService inspectionService;
    private final PartCategoryService categoryService;
    private final PartService partService;

    public InspectionPartController(InspectionPartService service,
                                    CarInspectionService inspectionService,
                                    PartCategoryService categoryService,
                                    PartService partService) {
        this.service = service;
        this.inspectionService = inspectionService;
        this.categoryService = categoryService;
        this.partService = partService;
    }

    @GetMapping
    public String list(Model model) {
        InspectionPartForm form = new InspectionPartForm();
        form.setDiagnosticMode(DiagnosticMode.LINEAR_WEAR);
        model.addAttribute("form", form);
        return populateModel(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") InspectionPartForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Позиция дефектовки добавлена (срочность и запчасть рассчитаны автоматически при выборе «Авто»).");
            return "redirect:/inspection-parts";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Для данного осмотра эта категория узла уже зафиксирована.");
            return populateModel(model, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        InspectionPart entity = service.findById(id);
        InspectionPartForm form = new InspectionPartForm(
                entity.getInspection().getId(),
                entity.getCategory().getId(),
                entity.getMeasuredWearPct(),
                entity.getRecommendedPart() != null ? entity.getRecommendedPart().getId() : null,
                entity.getReplacementUrgency()
        );
        DiagnosticMode detectedMode = DiagnosticMode.detectForCategory(entity.getCategory());
        form.setDiagnosticMode(detectedMode == DiagnosticMode.BINARY_DEFECT
                ? DiagnosticMode.BINARY_DEFECT
                : DiagnosticMode.LINEAR_WEAR);
        form.setDefectCondition(DefectCondition.fromStoredWear(entity.getMeasuredWearPct()));
        model.addAttribute("form", form);
        return populateModel(model, id);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") InspectionPartForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id);
        }
        try {
            service.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Позиция дефектовки обновлена.");
            return "redirect:/inspection-parts";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Для данного осмотра эта категория узла уже зафиксирована.");
            return populateModel(model, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Позиция дефектовки удалена.");
        return "redirect:/inspection-parts";
    }

    private String populateModel(Model model, Integer editId) {
        model.addAttribute("activePage", "inspection-parts");
        model.addAttribute("records", service.findAll());
        model.addAttribute("inspections", inspectionService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("parts", partService.findAll());
        model.addAttribute("urgencyOptions", URGENCY_OPTIONS);
        model.addAttribute("diagnosticModes", DiagnosticMode.values());
        model.addAttribute("defectConditions", DefectCondition.values());
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/inspection-parts" : "/inspection-parts/" + editId + "/edit");
        return "inspection-parts/list";
    }
}

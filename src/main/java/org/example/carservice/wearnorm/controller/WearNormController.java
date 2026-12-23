package org.example.carservice.wearnorm.controller;

import jakarta.validation.Valid;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.model.service.CarModelService;
import org.example.carservice.wearnorm.dto.WearNormForm;
import org.example.carservice.wearnorm.entity.WearNorm;
import org.example.carservice.wearnorm.service.WearNormService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code wear_norms}.
 */
@Controller
@RequestMapping("/wear-norms")
public class WearNormController {

    private final WearNormService service;
    private final PartCategoryService categoryService;
    private final CarModelService modelService;

    public WearNormController(WearNormService service,
                              PartCategoryService categoryService,
                              CarModelService modelService) {
        this.service = service;
        this.categoryService = categoryService;
        this.modelService = modelService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new WearNormForm());
        return populateModel(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") WearNormForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Норматив износа добавлен.");
            return "redirect:/wear-norms";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Норматив для данной пары «категория — модель» уже существует.");
            return populateModel(model, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        WearNorm norm = service.findById(id);
        model.addAttribute("form", new WearNormForm(
                norm.getCategory().getId(),
                norm.getModel().getId(),
                norm.getMaxSafeWearPct(),
                norm.getRecommendedReplaceKm()
        ));
        return populateModel(model, id);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") WearNormForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id);
        }
        try {
            service.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Норматив износа обновлён.");
            return "redirect:/wear-norms";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Норматив для данной пары «категория — модель» уже существует.");
            return populateModel(model, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Норматив износа удалён.");
        return "redirect:/wear-norms";
    }

    private String populateModel(Model model, Integer editId) {
        model.addAttribute("activePage", "wear-norms");
        model.addAttribute("norms", service.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("models", modelService.findAll());
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/wear-norms" : "/wear-norms/" + editId + "/edit");
        return "wear-norms/list";
    }
}

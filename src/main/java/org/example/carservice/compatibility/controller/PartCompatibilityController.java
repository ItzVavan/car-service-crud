package org.example.carservice.compatibility.controller;

import jakarta.validation.Valid;
import org.example.carservice.compatibility.dto.PartCompatibilityForm;
import org.example.carservice.compatibility.entity.PartCompatibility;
import org.example.carservice.compatibility.service.PartCompatibilityService;
import org.example.carservice.model.service.CarModelService;
import org.example.carservice.part.service.PartService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code part_compatibility}.
 */
@Controller
@RequestMapping("/compatibility")
public class PartCompatibilityController {

    private final PartCompatibilityService service;
    private final PartService partService;
    private final CarModelService modelService;

    public PartCompatibilityController(PartCompatibilityService service,
                                       PartService partService,
                                       CarModelService modelService) {
        this.service = service;
        this.partService = partService;
        this.modelService = modelService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new PartCompatibilityForm());
        return populateModel(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") PartCompatibilityForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Связь совместимости добавлена.");
            return "redirect:/compatibility";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Совместимость для этой запчасти и модели уже задана.");
            return populateModel(model, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        PartCompatibility entity = service.findById(id);
        model.addAttribute("form", new PartCompatibilityForm(
                entity.getPart().getId(),
                entity.getModel().getId(),
                Boolean.TRUE.equals(entity.getIsOem()),
                entity.getInstallationNotes()
        ));
        return populateModel(model, id);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") PartCompatibilityForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id);
        }
        try {
            service.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Совместимость обновлена.");
            return "redirect:/compatibility";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Совместимость для этой запчасти и модели уже задана.");
            return populateModel(model, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Связь совместимости удалена.");
        return "redirect:/compatibility";
    }

    private String populateModel(Model model, Integer editId) {
        model.addAttribute("activePage", "compatibility");
        model.addAttribute("compatibilities", service.findAll());
        model.addAttribute("parts", partService.findAll());
        model.addAttribute("models", modelService.findAll());
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/compatibility" : "/compatibility/" + editId + "/edit");
        return "compatibility/list";
    }
}

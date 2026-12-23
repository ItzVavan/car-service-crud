package org.example.carservice.category.controller;

import jakarta.validation.Valid;
import org.example.carservice.category.dto.PartCategoryForm;
import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.exception.DuplicateResourceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code part_categories}.
 */
@Controller
@RequestMapping("/categories")
public class PartCategoryController {

    private final PartCategoryService service;

    public PartCategoryController(PartCategoryService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new PartCategoryForm());
        return populateModel(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") PartCategoryForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Категория успешно добавлена.");
            return "redirect:/categories";
        } catch (DuplicateResourceException ex) {
            result.rejectValue("categoryName", "duplicate", ex.getMessage());
            return populateModel(model, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        PartCategory category = service.findById(id);
        model.addAttribute("form", new PartCategoryForm(
                category.getCategoryName(), category.getSystemType(), category.getDescription()));
        return populateModel(model, id);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") PartCategoryForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id);
        }
        try {
            service.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Категория обновлена.");
            return "redirect:/categories";
        } catch (DuplicateResourceException ex) {
            result.rejectValue("categoryName", "duplicate", ex.getMessage());
            return populateModel(model, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Категория удалена.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Нельзя удалить категорию: она используется в запчастях или дефектовке.");
        }
        return "redirect:/categories";
    }

    private String populateModel(Model model, Integer editId) {
        model.addAttribute("activePage", "categories");
        model.addAttribute("categories", service.findAll());
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/categories" : "/categories/" + editId + "/edit");
        return "categories/list";
    }
}

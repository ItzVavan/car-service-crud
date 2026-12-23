package org.example.carservice.part.controller;

import jakarta.validation.Valid;
import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.part.dto.PartForm;
import org.example.carservice.part.entity.Part;
import org.example.carservice.part.service.PartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code parts}.
 */
@Controller
@RequestMapping("/parts")
public class PartController {

    private final PartService service;
    private final PartCategoryService categoryService;

    public PartController(PartService service, PartCategoryService categoryService) {
        this.service = service;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(name = "search", required = false) String search, Model model) {
        model.addAttribute("form", new PartForm());
        return populateModel(model, null, search);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") PartForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Запчасть добавлена в каталог.");
            return "redirect:/parts";
        } catch (DuplicateResourceException ex) {
            result.rejectValue("articleOem", "duplicate", ex.getMessage());
            return populateModel(model, null, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        Part part = service.findById(id);
        model.addAttribute("form", new PartForm(
                part.getArticleOem(),
                part.getCategory().getId(),
                part.getPartName(),
                part.getManufacturerBrand(),
                part.getUnitPrice(),
                part.getStockQuantity()
        ));
        return populateModel(model, id, null);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") PartForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id, null);
        }
        try {
            service.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Запчасть обновлена.");
            return "redirect:/parts";
        } catch (DuplicateResourceException ex) {
            result.rejectValue("articleOem", "duplicate", ex.getMessage());
            return populateModel(model, id, null);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Запчасть удалена.");
        return "redirect:/parts";
    }

    private String populateModel(Model model, Integer editId, String search) {
        model.addAttribute("activePage", "parts");
        model.addAttribute("parts", service.search(search));
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/parts" : "/parts/" + editId + "/edit");
        return "parts/list";
    }
}

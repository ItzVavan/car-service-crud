package org.example.carservice.brand.controller;

import jakarta.validation.Valid;
import org.example.carservice.brand.dto.CarBrandForm;
import org.example.carservice.brand.entity.CarBrand;
import org.example.carservice.brand.service.CarBrandService;
import org.example.carservice.exception.DuplicateResourceException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code car_brands}.
 */
@Controller
@RequestMapping("/brands")
public class CarBrandController {

    private final CarBrandService service;

    public CarBrandController(CarBrandService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(name = "search", required = false) String search, Model model) {
        model.addAttribute("form", new CarBrandForm());
        return populateModel(model, null, search);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CarBrandForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Марка успешно добавлена.");
            return "redirect:/brands";
        } catch (DuplicateResourceException ex) {
            result.rejectValue("brandName", "duplicate", ex.getMessage());
            return populateModel(model, null, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        CarBrand brand = service.findById(id);
        model.addAttribute("form", new CarBrandForm(brand.getBrandName(), brand.getCountryOrigin()));
        return populateModel(model, id, null);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") CarBrandForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id, null);
        }
        try {
            service.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Марка обновлена.");
            return "redirect:/brands";
        } catch (DuplicateResourceException ex) {
            result.rejectValue("brandName", "duplicate", ex.getMessage());
            return populateModel(model, id, null);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Марка удалена.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Нельзя удалить марку, пока к ней привязаны модели автомобилей.");
        }
        return "redirect:/brands";
    }

    private String populateModel(Model model, Integer editId, String search) {
        model.addAttribute("activePage", "brands");
        model.addAttribute("brands", service.search(search));
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/brands" : "/brands/" + editId + "/edit");
        return "brands/list";
    }
}

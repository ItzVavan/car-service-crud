package org.example.carservice.model.controller;

import jakarta.validation.Valid;
import org.example.carservice.brand.service.CarBrandService;
import org.example.carservice.model.dto.CarModelForm;
import org.example.carservice.model.entity.CarModel;
import org.example.carservice.model.service.CarModelService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code car_models}.
 */
@Controller
@RequestMapping("/models")
public class CarModelController {

    private final CarModelService service;
    private final CarBrandService brandService;

    public CarModelController(CarModelService service, CarBrandService brandService) {
        this.service = service;
        this.brandService = brandService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new CarModelForm());
        return populateModel(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CarModelForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Модель успешно добавлена.");
            return "redirect:/models";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Такая комбинация марки, модели и поколения уже существует.");
            return populateModel(model, null);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        CarModel carModel = service.findById(id);
        model.addAttribute("form", new CarModelForm(
                carModel.getBrand().getId(),
                carModel.getModelName(),
                carModel.getGeneration(),
                carModel.getBodyType()
        ));
        return populateModel(model, id);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") CarModelForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id);
        }
        try {
            service.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Модель обновлена.");
            return "redirect:/models";
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("errorMessage", "Такая комбинация марки, модели и поколения уже существует.");
            return populateModel(model, id);
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Модель удалена.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Нельзя удалить модель: на неё ссылаются зарегистрированные автомобили.");
        }
        return "redirect:/models";
    }

    private String populateModel(Model model, Integer editId) {
        model.addAttribute("activePage", "models");
        model.addAttribute("models", service.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/models" : "/models/" + editId + "/edit");
        return "models/list";
    }
}

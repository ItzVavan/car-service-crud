package org.example.carservice.inspection.controller;

import jakarta.validation.Valid;
import org.example.carservice.car.service.CarService;
import org.example.carservice.inspection.dto.CarInspectionForm;
import org.example.carservice.inspection.entity.CarInspection;
import org.example.carservice.inspection.service.CarInspectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code car_inspections}.
 */
@Controller
@RequestMapping("/inspections")
public class CarInspectionController {

    private final CarInspectionService service;
    private final CarService carService;

    public CarInspectionController(CarInspectionService service, CarService carService) {
        this.service = service;
        this.carService = carService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new CarInspectionForm());
        return populateModel(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CarInspectionForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null);
        }
        service.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "Осмотр успешно добавлен.");
        return "redirect:/inspections";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Integer id, Model model) {
        CarInspection inspection = service.findById(id);
        model.addAttribute("form", new CarInspectionForm(
                inspection.getCar().getVin(),
                inspection.getInspectionDate(),
                inspection.getOdometerValue(),
                inspection.getInspectorFio(),
                inspection.getGeneralVerdict()
        ));
        return populateModel(model, id);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") Integer id,
                         @Valid @ModelAttribute("form") CarInspectionForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, id);
        }
        service.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "Осмотр обновлён.");
        return "redirect:/inspections";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Осмотр и его дефектовка удалены.");
        return "redirect:/inspections";
    }

    private String populateModel(Model model, Integer editId) {
        model.addAttribute("activePage", "inspections");
        model.addAttribute("inspections", service.findAll());
        model.addAttribute("cars", carService.findAll());
        model.addAttribute("editId", editId);
        model.addAttribute("formAction", editId == null ? "/inspections" : "/inspections/" + editId + "/edit");
        return "inspections/list";
    }
}

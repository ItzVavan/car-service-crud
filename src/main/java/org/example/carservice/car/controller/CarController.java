package org.example.carservice.car.controller;

import jakarta.validation.Valid;
import org.example.carservice.car.dto.CarForm;
import org.example.carservice.car.entity.Car;
import org.example.carservice.car.service.CarService;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.model.service.CarModelService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC контроллер для CRUD-операций над таблицей {@code cars}.
 */
@Controller
@RequestMapping("/cars")
public class CarController {

    private final CarService service;
    private final CarModelService modelService;

    public CarController(CarService service, CarModelService modelService) {
        this.service = service;
        this.modelService = modelService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new CarForm());
        return populateModel(model, null);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CarForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return populateModel(model, null);
        }
        try {
            service.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Автомобиль успешно добавлен.");
            return "redirect:/cars";
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateModel(model, null);
        }
    }

    @GetMapping("/{vin}/edit")
    public String editForm(@PathVariable("vin") String vin, Model model) {
        Car car = service.findByVin(vin);
        model.addAttribute("form", new CarForm(
                car.getVin(),
                car.getModel().getId(),
                car.getLicensePlate(),
                car.getProductionYear(),
                car.getCurrentMileage()
        ));
        return populateModel(model, car.getVin());
    }

    @PostMapping("/{vin}/edit")
    public String update(@PathVariable("vin") String vin,
                         @Valid @ModelAttribute("form") CarForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setVin(vin);
        if (result.hasErrors()) {
            return populateModel(model, vin);
        }
        try {
            service.update(vin, form);
            redirectAttributes.addFlashAttribute("successMessage", "Данные автомобиля обновлены.");
            return "redirect:/cars";
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return populateModel(model, vin);
        }
    }

    @PostMapping("/{vin}/delete")
    public String delete(@PathVariable("vin") String vin, RedirectAttributes redirectAttributes) {
        service.delete(vin);
        redirectAttributes.addFlashAttribute("successMessage", "Автомобиль и связанные осмотры удалены.");
        return "redirect:/cars";
    }

    private String populateModel(Model model, String editVin) {
        model.addAttribute("activePage", "cars");
        model.addAttribute("cars", service.findAll());
        model.addAttribute("models", modelService.findAll());
        model.addAttribute("editVin", editVin);
        model.addAttribute("formAction", editVin == null ? "/cars" : "/cars/" + editVin + "/edit");
        return "cars/list";
    }
}

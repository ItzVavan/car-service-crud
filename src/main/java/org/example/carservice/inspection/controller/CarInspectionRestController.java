package org.example.carservice.inspection.controller;

import jakarta.validation.Valid;
import org.example.carservice.inspection.dto.CarInspectionForm;
import org.example.carservice.inspection.dto.CarInspectionResponse;
import org.example.carservice.inspection.service.CarInspectionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code car_inspections}.
 */
@RestController
@RequestMapping("/api/inspections")
public class CarInspectionRestController {

    private final CarInspectionService service;

    public CarInspectionRestController(CarInspectionService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarInspectionResponse> findAll() {
        return service.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CarInspectionResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<CarInspectionResponse> create(@Valid @RequestBody CarInspectionForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public CarInspectionResponse update(@PathVariable("id") Integer id, @Valid @RequestBody CarInspectionForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

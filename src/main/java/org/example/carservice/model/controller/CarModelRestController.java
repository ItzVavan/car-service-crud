package org.example.carservice.model.controller;

import jakarta.validation.Valid;
import org.example.carservice.model.dto.CarModelForm;
import org.example.carservice.model.dto.CarModelResponse;
import org.example.carservice.model.service.CarModelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code car_models}.
 */
@RestController
@RequestMapping("/api/models")
public class CarModelRestController {

    private final CarModelService service;

    public CarModelRestController(CarModelService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarModelResponse> findAll() {
        return service.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CarModelResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<CarModelResponse> create(@Valid @RequestBody CarModelForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public CarModelResponse update(@PathVariable("id") Integer id, @Valid @RequestBody CarModelForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package org.example.carservice.brand.controller;

import jakarta.validation.Valid;
import org.example.carservice.brand.dto.CarBrandForm;
import org.example.carservice.brand.dto.CarBrandResponse;
import org.example.carservice.brand.service.CarBrandService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code car_brands}.
 */
@RestController
@RequestMapping("/api/brands")
public class CarBrandRestController {

    private final CarBrandService service;

    public CarBrandRestController(CarBrandService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarBrandResponse> findAll(@RequestParam(name = "search", required = false) String search) {
        return service.search(search).stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CarBrandResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<CarBrandResponse> create(@Valid @RequestBody CarBrandForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public CarBrandResponse update(@PathVariable("id") Integer id, @Valid @RequestBody CarBrandForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package org.example.carservice.car.controller;

import jakarta.validation.Valid;
import org.example.carservice.car.dto.CarForm;
import org.example.carservice.car.dto.CarResponse;
import org.example.carservice.car.service.CarService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code cars}.
 */
@RestController
@RequestMapping("/api/cars")
public class CarRestController {

    private final CarService service;

    public CarRestController(CarService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarResponse> findAll() {
        return service.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{vin}")
    public CarResponse findByVin(@PathVariable("vin") String vin) {
        return service.toResponse(service.findByVin(vin));
    }

    @PostMapping
    public ResponseEntity<CarResponse> create(@Valid @RequestBody CarForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{vin}")
    public CarResponse update(@PathVariable("vin") String vin, @Valid @RequestBody CarForm request) {
        request.setVin(vin);
        return service.toResponse(service.update(vin, request));
    }

    @DeleteMapping("/{vin}")
    public ResponseEntity<Void> delete(@PathVariable("vin") String vin) {
        service.delete(vin);
        return ResponseEntity.noContent().build();
    }
}

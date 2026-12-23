package org.example.carservice.compatibility.controller;

import jakarta.validation.Valid;
import org.example.carservice.compatibility.dto.PartCompatibilityForm;
import org.example.carservice.compatibility.dto.PartCompatibilityResponse;
import org.example.carservice.compatibility.service.PartCompatibilityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code part_compatibility}.
 */
@RestController
@RequestMapping("/api/compatibility")
public class PartCompatibilityRestController {

    private final PartCompatibilityService service;

    public PartCompatibilityRestController(PartCompatibilityService service) {
        this.service = service;
    }

    @GetMapping
    public List<PartCompatibilityResponse> findAll() {
        return service.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PartCompatibilityResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<PartCompatibilityResponse> create(@Valid @RequestBody PartCompatibilityForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public PartCompatibilityResponse update(@PathVariable("id") Integer id,
                                            @Valid @RequestBody PartCompatibilityForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

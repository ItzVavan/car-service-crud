package org.example.carservice.wearnorm.controller;

import jakarta.validation.Valid;
import org.example.carservice.wearnorm.dto.WearNormForm;
import org.example.carservice.wearnorm.dto.WearNormResponse;
import org.example.carservice.wearnorm.service.WearNormService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code wear_norms}.
 */
@RestController
@RequestMapping("/api/wear-norms")
public class WearNormRestController {

    private final WearNormService service;

    public WearNormRestController(WearNormService service) {
        this.service = service;
    }

    @GetMapping
    public List<WearNormResponse> findAll() {
        return service.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public WearNormResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<WearNormResponse> create(@Valid @RequestBody WearNormForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public WearNormResponse update(@PathVariable("id") Integer id, @Valid @RequestBody WearNormForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

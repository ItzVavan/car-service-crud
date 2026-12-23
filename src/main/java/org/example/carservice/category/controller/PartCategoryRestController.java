package org.example.carservice.category.controller;

import jakarta.validation.Valid;
import org.example.carservice.category.dto.PartCategoryForm;
import org.example.carservice.category.dto.PartCategoryResponse;
import org.example.carservice.category.service.PartCategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code part_categories}.
 */
@RestController
@RequestMapping("/api/categories")
public class PartCategoryRestController {

    private final PartCategoryService service;

    public PartCategoryRestController(PartCategoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<PartCategoryResponse> findAll() {
        return service.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PartCategoryResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<PartCategoryResponse> create(@Valid @RequestBody PartCategoryForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public PartCategoryResponse update(@PathVariable("id") Integer id, @Valid @RequestBody PartCategoryForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

package org.example.carservice.defect.controller;

import jakarta.validation.Valid;
import org.example.carservice.defect.dto.InspectionPartForm;
import org.example.carservice.defect.dto.InspectionPartResponse;
import org.example.carservice.defect.service.InspectionPartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code inspection_parts}.
 */
@RestController
@RequestMapping("/api/inspection-parts")
public class InspectionPartRestController {

    private final InspectionPartService service;

    public InspectionPartRestController(InspectionPartService service) {
        this.service = service;
    }

    @GetMapping
    public List<InspectionPartResponse> findAll() {
        return service.findAll().stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public InspectionPartResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<InspectionPartResponse> create(@Valid @RequestBody InspectionPartForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public InspectionPartResponse update(@PathVariable("id") Integer id,
                                         @Valid @RequestBody InspectionPartForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

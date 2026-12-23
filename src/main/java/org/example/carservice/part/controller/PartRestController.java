package org.example.carservice.part.controller;

import jakarta.validation.Valid;
import org.example.carservice.part.dto.PartForm;
import org.example.carservice.part.dto.PartResponse;
import org.example.carservice.part.service.PartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API контроллер для таблицы {@code parts}.
 */
@RestController
@RequestMapping("/api/parts")
public class PartRestController {

    private final PartService service;

    public PartRestController(PartService service) {
        this.service = service;
    }

    @GetMapping
    public List<PartResponse> findAll(@RequestParam(name = "search", required = false) String search) {
        return service.search(search).stream().map(service::toResponse).toList();
    }

    @GetMapping("/{id}")
    public PartResponse findById(@PathVariable("id") Integer id) {
        return service.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<PartResponse> create(@Valid @RequestBody PartForm request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.toResponse(service.create(request)));
    }

    @PutMapping("/{id}")
    public PartResponse update(@PathVariable("id") Integer id, @Valid @RequestBody PartForm request) {
        return service.toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

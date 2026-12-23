package org.example.carservice.compatibility.service;

import org.example.carservice.compatibility.dto.PartCompatibilityForm;
import org.example.carservice.compatibility.dto.PartCompatibilityResponse;
import org.example.carservice.compatibility.entity.PartCompatibility;
import org.example.carservice.compatibility.repository.PartCompatibilityRepository;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.model.service.CarModelService;
import org.example.carservice.part.service.PartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для матрицы совместимости запчастей и моделей.
 */
@Service
public class PartCompatibilityService {

    private final PartCompatibilityRepository repository;
    private final PartService partService;
    private final CarModelService modelService;

    public PartCompatibilityService(PartCompatibilityRepository repository,
                                    PartService partService,
                                    CarModelService modelService) {
        this.repository = repository;
        this.partService = partService;
        this.modelService = modelService;
    }

    public List<PartCompatibility> findAll() {
        return repository.findAllByOrderByIdAsc();
    }

    public long count() {
        return repository.count();
    }

    public PartCompatibility findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Запись совместимости с ID " + id + " не найдена"));
    }

    @Transactional
    public PartCompatibility create(PartCompatibilityForm form) {
        return repository.save(new PartCompatibility(
                partService.findById(form.getPartId()),
                modelService.findById(form.getModelId()),
                form.getIsOem(),
                normalizeOptional(form.getInstallationNotes())
        ));
    }

    @Transactional
    public PartCompatibility update(Integer id, PartCompatibilityForm form) {
        PartCompatibility entity = findById(id);
        entity.setPart(partService.findById(form.getPartId()));
        entity.setModel(modelService.findById(form.getModelId()));
        entity.setIsOem(form.getIsOem());
        entity.setInstallationNotes(normalizeOptional(form.getInstallationNotes()));
        return repository.save(entity);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public PartCompatibilityResponse toResponse(PartCompatibility entity) {
        return new PartCompatibilityResponse(
                entity.getId(),
                entity.getPart().getId(),
                entity.getPart().getDisplayLabel(),
                entity.getModel().getId(),
                entity.getModel().getDisplayName(),
                entity.getIsOem(),
                entity.getInstallationNotes()
        );
    }

    private String normalizeOptional(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

package org.example.carservice.wearnorm.service;

import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.model.service.CarModelService;
import org.example.carservice.wearnorm.dto.WearNormForm;
import org.example.carservice.wearnorm.dto.WearNormResponse;
import org.example.carservice.wearnorm.entity.WearNorm;
import org.example.carservice.wearnorm.repository.WearNormRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для управления нормативами износа.
 */
@Service
public class WearNormService {

    private final WearNormRepository repository;
    private final PartCategoryService categoryService;
    private final CarModelService modelService;

    public WearNormService(WearNormRepository repository,
                           PartCategoryService categoryService,
                           CarModelService modelService) {
        this.repository = repository;
        this.categoryService = categoryService;
        this.modelService = modelService;
    }

    public List<WearNorm> findAll() {
        return repository.findAllByOrderByIdAsc();
    }

    public long count() {
        return repository.count();
    }

    public WearNorm findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Норматив износа с ID " + id + " не найден"));
    }

    @Transactional
    public WearNorm create(WearNormForm form) {
        return repository.save(new WearNorm(
                categoryService.findById(form.getCategoryId()),
                modelService.findById(form.getModelId()),
                form.getMaxSafeWearPct(),
                form.getRecommendedReplaceKm()
        ));
    }

    @Transactional
    public WearNorm update(Integer id, WearNormForm form) {
        WearNorm norm = findById(id);
        norm.setCategory(categoryService.findById(form.getCategoryId()));
        norm.setModel(modelService.findById(form.getModelId()));
        norm.setMaxSafeWearPct(form.getMaxSafeWearPct());
        norm.setRecommendedReplaceKm(form.getRecommendedReplaceKm());
        return repository.save(norm);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public WearNormResponse toResponse(WearNorm norm) {
        return new WearNormResponse(
                norm.getId(),
                norm.getCategory().getId(),
                norm.getCategory().getCategoryName(),
                norm.getModel().getId(),
                norm.getModel().getDisplayName(),
                norm.getMaxSafeWearPct(),
                norm.getRecommendedReplaceKm()
        );
    }
}

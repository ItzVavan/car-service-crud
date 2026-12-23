package org.example.carservice.defect.service;

import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.defect.dto.InspectionPartForm;
import org.example.carservice.defect.dto.InspectionPartResponse;
import org.example.carservice.defect.entity.InspectionPart;
import org.example.carservice.defect.repository.InspectionPartRepository;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.inspection.service.CarInspectionService;
import org.example.carservice.part.entity.Part;
import org.example.carservice.part.service.PartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для дефектовочных ведомостей.
 */
@Service
public class InspectionPartService {

    private final InspectionPartRepository repository;
    private final CarInspectionService inspectionService;
    private final PartCategoryService categoryService;
    private final PartService partService;

    public InspectionPartService(InspectionPartRepository repository,
                                 CarInspectionService inspectionService,
                                 PartCategoryService categoryService,
                                 PartService partService) {
        this.repository = repository;
        this.inspectionService = inspectionService;
        this.categoryService = categoryService;
        this.partService = partService;
    }

    public List<InspectionPart> findAll() {
        return repository.findAllByOrderByIdDesc();
    }

    public List<InspectionPart> findCritical() {
        return repository.findByReplacementUrgencyOrderByMeasuredWearPctDesc("Критическая");
    }

    public long count() {
        return repository.count();
    }

    public InspectionPart findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Запись дефектовки с ID " + id + " не найдена"));
    }

    @Transactional
    public InspectionPart create(InspectionPartForm form) {
        Part recommended = form.getRecommendedPartId() != null
                ? partService.findById(form.getRecommendedPartId())
                : null;
        return repository.save(new InspectionPart(
                inspectionService.findById(form.getInspectionId()),
                categoryService.findById(form.getCategoryId()),
                form.getMeasuredWearPct(),
                recommended,
                form.getReplacementUrgency()
        ));
    }

    @Transactional
    public InspectionPart update(Integer id, InspectionPartForm form) {
        InspectionPart entity = findById(id);
        Part recommended = form.getRecommendedPartId() != null
                ? partService.findById(form.getRecommendedPartId())
                : null;
        entity.setInspection(inspectionService.findById(form.getInspectionId()));
        entity.setCategory(categoryService.findById(form.getCategoryId()));
        entity.setMeasuredWearPct(form.getMeasuredWearPct());
        entity.setRecommendedPart(recommended);
        entity.setReplacementUrgency(form.getReplacementUrgency());
        return repository.save(entity);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public InspectionPartResponse toResponse(InspectionPart entity) {
        return new InspectionPartResponse(
                entity.getId(),
                entity.getInspection().getId(),
                entity.getInspection().getDisplayLabel(),
                entity.getCategory().getId(),
                entity.getCategory().getCategoryName(),
                entity.getMeasuredWearPct(),
                entity.getRecommendedPart() != null ? entity.getRecommendedPart().getId() : null,
                entity.getRecommendedPart() != null ? entity.getRecommendedPart().getPartName() : null,
                entity.getReplacementUrgency()
        );
    }
}

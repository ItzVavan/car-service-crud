package org.example.carservice.model.service;

import org.example.carservice.brand.entity.CarBrand;
import org.example.carservice.brand.service.CarBrandService;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.model.dto.CarModelForm;
import org.example.carservice.model.dto.CarModelResponse;
import org.example.carservice.model.entity.CarModel;
import org.example.carservice.model.repository.CarModelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для управления моделями автомобилей.
 */
@Service
public class CarModelService {

    private final CarModelRepository repository;
    private final CarBrandService brandService;

    public CarModelService(CarModelRepository repository, CarBrandService brandService) {
        this.repository = repository;
        this.brandService = brandService;
    }

    public List<CarModel> findAll() {
        return repository.findAllByOrderByBrandBrandNameAscModelNameAsc();
    }

    public long count() {
        return repository.count();
    }

    public CarModel findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Модель с ID " + id + " не найдена"));
    }

    @Transactional
    public CarModel create(CarModelForm form) {
        CarBrand brand = brandService.findById(form.getBrandId());
        return repository.save(new CarModel(
                brand, form.getModelName().trim(), normalizeOptional(form.getGeneration()), form.getBodyType().trim()));
    }

    @Transactional
    public CarModel update(Integer id, CarModelForm form) {
        CarModel model = findById(id);
        model.setBrand(brandService.findById(form.getBrandId()));
        model.setModelName(form.getModelName().trim());
        model.setGeneration(normalizeOptional(form.getGeneration()));
        model.setBodyType(form.getBodyType().trim());
        return repository.save(model);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public CarModelResponse toResponse(CarModel model) {
        return new CarModelResponse(
                model.getId(),
                model.getBrand().getId(),
                model.getBrand().getBrandName(),
                model.getModelName(),
                model.getGeneration(),
                model.getBodyType()
        );
    }

    private String normalizeOptional(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

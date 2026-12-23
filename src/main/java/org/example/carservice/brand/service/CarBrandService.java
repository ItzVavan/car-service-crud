package org.example.carservice.brand.service;

import org.example.carservice.brand.dto.CarBrandForm;
import org.example.carservice.brand.dto.CarBrandResponse;
import org.example.carservice.brand.entity.CarBrand;
import org.example.carservice.brand.repository.CarBrandRepository;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для управления марками автомобилей.
 */
@Service
public class CarBrandService {

    private final CarBrandRepository repository;

    public CarBrandService(CarBrandRepository repository) {
        this.repository = repository;
    }

    public List<CarBrand> findAll() {
        return repository.findAllByOrderByBrandNameAsc();
    }

    public List<CarBrand> search(String search) {
        if (search == null || search.isBlank()) {
            return findAll();
        }
        return repository.findByBrandNameContainingIgnoreCaseOrderByBrandNameAsc(search.trim());
    }

    public long count() {
        return repository.count();
    }

    public CarBrand findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Марка с ID " + id + " не найдена"));
    }

    @Transactional
    public CarBrand create(CarBrandForm form) {
        String name = form.getBrandName().trim();
        if (repository.findByBrandNameIgnoreCase(name).isPresent()) {
            throw new DuplicateResourceException("Марка «" + name + "» уже существует");
        }
        return repository.save(new CarBrand(name, form.getCountryOrigin().trim()));
    }

    @Transactional
    public CarBrand update(Integer id, CarBrandForm form) {
        CarBrand brand = findById(id);
        String name = form.getBrandName().trim();
        repository.findByBrandNameIgnoreCase(name)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Марка «" + name + "» уже существует");
                });
        brand.setBrandName(name);
        brand.setCountryOrigin(form.getCountryOrigin().trim());
        return repository.save(brand);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public CarBrandResponse toResponse(CarBrand brand) {
        return new CarBrandResponse(brand.getId(), brand.getBrandName(), brand.getCountryOrigin());
    }
}

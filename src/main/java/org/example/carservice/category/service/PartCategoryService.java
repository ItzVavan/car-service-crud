package org.example.carservice.category.service;

import org.example.carservice.category.dto.PartCategoryForm;
import org.example.carservice.category.dto.PartCategoryResponse;
import org.example.carservice.category.entity.PartCategory;
import org.example.carservice.category.repository.PartCategoryRepository;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для категорий узлов и запчастей.
 */
@Service
public class PartCategoryService {

    private final PartCategoryRepository repository;

    public PartCategoryService(PartCategoryRepository repository) {
        this.repository = repository;
    }

    public List<PartCategory> findAll() {
        return repository.findAllByOrderByCategoryNameAsc();
    }

    public long count() {
        return repository.count();
    }

    public PartCategory findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Категория с ID " + id + " не найдена"));
    }

    @Transactional
    public PartCategory create(PartCategoryForm form) {
        String name = form.getCategoryName().trim();
        if (repository.findByCategoryNameIgnoreCase(name).isPresent()) {
            throw new DuplicateResourceException("Категория «" + name + "» уже существует");
        }
        return repository.save(new PartCategory(
                name, form.getSystemType().trim(), normalizeOptional(form.getDescription())));
    }

    @Transactional
    public PartCategory update(Integer id, PartCategoryForm form) {
        PartCategory category = findById(id);
        String name = form.getCategoryName().trim();
        repository.findByCategoryNameIgnoreCase(name)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Категория «" + name + "» уже существует");
                });
        category.setCategoryName(name);
        category.setSystemType(form.getSystemType().trim());
        category.setDescription(normalizeOptional(form.getDescription()));
        return repository.save(category);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public PartCategoryResponse toResponse(PartCategory category) {
        return new PartCategoryResponse(
                category.getId(),
                category.getCategoryName(),
                category.getSystemType(),
                category.getDescription()
        );
    }

    private String normalizeOptional(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

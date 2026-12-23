package org.example.carservice.part.service;

import org.example.carservice.category.service.PartCategoryService;
import org.example.carservice.exception.DuplicateResourceException;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.part.dto.PartForm;
import org.example.carservice.part.dto.PartResponse;
import org.example.carservice.part.entity.Part;
import org.example.carservice.part.repository.PartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис бизнес-логики для каталога автозапчастей.
 */
@Service
public class PartService {

    private final PartRepository repository;
    private final PartCategoryService categoryService;

    public PartService(PartRepository repository, PartCategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    public List<Part> findAll() {
        return repository.findAllByOrderByPartNameAsc();
    }

    public List<Part> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.trim();
        return repository.findByPartNameContainingIgnoreCaseOrArticleOemContainingIgnoreCaseOrderByPartNameAsc(q, q);
    }

    public long count() {
        return repository.count();
    }

    public Part findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Запчасть с ID " + id + " не найдена"));
    }

    @Transactional
    public Part create(PartForm form) {
        String article = form.getArticleOem().trim().toUpperCase();
        if (repository.findByArticleOemIgnoreCase(article).isPresent()) {
            throw new DuplicateResourceException("Запчасть с артикулом «" + article + "» уже существует");
        }
        return repository.save(new Part(
                article,
                categoryService.findById(form.getCategoryId()),
                form.getPartName().trim(),
                form.getManufacturerBrand().trim(),
                form.getUnitPrice(),
                form.getStockQuantity()
        ));
    }

    @Transactional
    public Part update(Integer id, PartForm form) {
        Part part = findById(id);
        String article = form.getArticleOem().trim().toUpperCase();
        repository.findByArticleOemIgnoreCase(article)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Запчасть с артикулом «" + article + "» уже существует");
                });
        part.setArticleOem(article);
        part.setCategory(categoryService.findById(form.getCategoryId()));
        part.setPartName(form.getPartName().trim());
        part.setManufacturerBrand(form.getManufacturerBrand().trim());
        part.setUnitPrice(form.getUnitPrice());
        part.setStockQuantity(form.getStockQuantity());
        return repository.save(part);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public PartResponse toResponse(Part part) {
        return new PartResponse(
                part.getId(),
                part.getArticleOem(),
                part.getCategory().getId(),
                part.getCategory().getCategoryName(),
                part.getPartName(),
                part.getManufacturerBrand(),
                part.getUnitPrice(),
                part.getStockQuantity()
        );
    }
}

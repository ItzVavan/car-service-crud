package org.example.carservice.inspection.service;

import org.example.carservice.car.service.CarService;
import org.example.carservice.exception.ResourceNotFoundException;
import org.example.carservice.inspection.dto.CarInspectionForm;
import org.example.carservice.inspection.dto.CarInspectionResponse;
import org.example.carservice.inspection.entity.CarInspection;
import org.example.carservice.inspection.repository.CarInspectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис бизнес-логики для журнала диагностических осмотров.
 */
@Service
public class CarInspectionService {

    private final CarInspectionRepository repository;
    private final CarService carService;

    public CarInspectionService(CarInspectionRepository repository, CarService carService) {
        this.repository = repository;
        this.carService = carService;
    }

    public List<CarInspection> findAll() {
        return repository.findAllByOrderByInspectionDateDesc();
    }

    public long count() {
        return repository.count();
    }

    public CarInspection findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Осмотр с ID " + id + " не найден"));
    }

    @Transactional
    public CarInspection create(CarInspectionForm form) {
        LocalDateTime date = form.getInspectionDate() != null
                ? form.getInspectionDate()
                : LocalDateTime.now().withSecond(0).withNano(0);
        return repository.save(new CarInspection(
                carService.findByVin(form.getVin()),
                date,
                form.getOdometerValue(),
                form.getInspectorFio().trim(),
                normalizeOptional(form.getGeneralVerdict())
        ));
    }

    @Transactional
    public CarInspection update(Integer id, CarInspectionForm form) {
        CarInspection inspection = findById(id);
        inspection.setCar(carService.findByVin(form.getVin()));
        inspection.setInspectionDate(form.getInspectionDate() != null
                ? form.getInspectionDate()
                : LocalDateTime.now().withSecond(0).withNano(0));
        inspection.setOdometerValue(form.getOdometerValue());
        inspection.setInspectorFio(form.getInspectorFio().trim());
        inspection.setGeneralVerdict(normalizeOptional(form.getGeneralVerdict()));
        return repository.save(inspection);
    }

    @Transactional
    public void delete(Integer id) {
        repository.delete(findById(id));
    }

    public CarInspectionResponse toResponse(CarInspection inspection) {
        return new CarInspectionResponse(
                inspection.getId(),
                inspection.getCar().getVin(),
                inspection.getCar().getLicensePlate(),
                inspection.getInspectionDate(),
                inspection.getOdometerValue(),
                inspection.getInspectorFio(),
                inspection.getGeneralVerdict()
        );
    }

    private String normalizeOptional(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

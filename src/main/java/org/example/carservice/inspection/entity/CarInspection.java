package org.example.carservice.inspection.entity;

import jakarta.persistence.*;
import org.example.carservice.car.entity.Car;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * JPA-сущность диагностического осмотра автомобиля (таблица {@code car_inspections}).
 */
@Entity
@Table(name = "car_inspections")
public class CarInspection {

    private static final DateTimeFormatter LABEL_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inspection_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vin", nullable = false)
    private Car car;

    @Column(name = "inspection_date")
    private LocalDateTime inspectionDate;

    @Column(name = "odometer_value", nullable = false)
    private Integer odometerValue;

    @Column(name = "inspector_fio", nullable = false, length = 100)
    private String inspectorFio;

    @Column(name = "general_verdict", columnDefinition = "TEXT")
    private String generalVerdict;

    public CarInspection() {
    }

    public CarInspection(Car car, LocalDateTime inspectionDate, Integer odometerValue,
                         String inspectorFio, String generalVerdict) {
        this.car = car;
        this.inspectionDate = inspectionDate;
        this.odometerValue = odometerValue;
        this.inspectorFio = inspectorFio;
        this.generalVerdict = generalVerdict;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public LocalDateTime getInspectionDate() {
        return inspectionDate;
    }

    public void setInspectionDate(LocalDateTime inspectionDate) {
        this.inspectionDate = inspectionDate;
    }

    public Integer getOdometerValue() {
        return odometerValue;
    }

    public void setOdometerValue(Integer odometerValue) {
        this.odometerValue = odometerValue;
    }

    public String getInspectorFio() {
        return inspectorFio;
    }

    public void setInspectorFio(String inspectorFio) {
        this.inspectorFio = inspectorFio;
    }

    public String getGeneralVerdict() {
        return generalVerdict;
    }

    public void setGeneralVerdict(String generalVerdict) {
        this.generalVerdict = generalVerdict;
    }

    public String getFormattedDate() {
        return inspectionDate != null ? inspectionDate.format(LABEL_FORMATTER) : "—";
    }

    public String getDisplayLabel() {
        return "Осмотр №" + id + " (" + getFormattedDate() + ") — " + (car != null ? car.getLicensePlate() : "");
    }
}

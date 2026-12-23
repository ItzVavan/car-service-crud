package org.example.carservice.compatibility.entity;

import jakarta.persistence.*;
import org.example.carservice.model.entity.CarModel;
import org.example.carservice.part.entity.Part;

/**
 * JPA-сущность совместимости запчасти с моделью автомобиля (таблица {@code part_compatibility}, связь M:M).
 */
@Entity
@Table(name = "part_compatibility")
public class PartCompatibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "compatibility_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "part_id", nullable = false)
    private Part part;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private CarModel model;

    @Column(name = "is_oem", nullable = false)
    private Boolean isOem = Boolean.FALSE;

    @Column(name = "installation_notes", length = 150)
    private String installationNotes;

    public PartCompatibility() {
    }

    public PartCompatibility(Part part, CarModel model, Boolean isOem, String installationNotes) {
        this.part = part;
        this.model = model;
        this.isOem = isOem != null ? isOem : Boolean.FALSE;
        this.installationNotes = installationNotes;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Part getPart() {
        return part;
    }

    public void setPart(Part part) {
        this.part = part;
    }

    public CarModel getModel() {
        return model;
    }

    public void setModel(CarModel model) {
        this.model = model;
    }

    public Boolean getIsOem() {
        return isOem;
    }

    public void setIsOem(Boolean isOem) {
        this.isOem = isOem != null ? isOem : Boolean.FALSE;
    }

    public String getInstallationNotes() {
        return installationNotes;
    }

    public void setInstallationNotes(String installationNotes) {
        this.installationNotes = installationNotes;
    }
}

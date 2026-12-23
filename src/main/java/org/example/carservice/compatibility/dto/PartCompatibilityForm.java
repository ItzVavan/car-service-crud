package org.example.carservice.compatibility.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO-форма создания и редактирования совместимости запчасти и модели.
 */
public class PartCompatibilityForm {

    @NotNull(message = "Выберите запчасть")
    private Integer partId;

    @NotNull(message = "Выберите модель автомобиля")
    private Integer modelId;

    private boolean isOem = false;

    @Size(max = 150, message = "Примечания не могут превышать 150 символов")
    private String installationNotes = "";

    public PartCompatibilityForm() {
    }

    public PartCompatibilityForm(Integer partId, Integer modelId, boolean isOem, String installationNotes) {
        this.partId = partId;
        this.modelId = modelId;
        this.isOem = isOem;
        this.installationNotes = installationNotes == null ? "" : installationNotes;
    }

    public Integer getPartId() {
        return partId;
    }

    public void setPartId(Integer partId) {
        this.partId = partId;
    }

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }

    public boolean getIsOem() {
        return isOem;
    }

    public void setIsOem(boolean isOem) {
        this.isOem = isOem;
    }

    public String getInstallationNotes() {
        return installationNotes;
    }

    public void setInstallationNotes(String installationNotes) {
        this.installationNotes = installationNotes;
    }
}

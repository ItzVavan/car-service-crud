package org.example.carservice.inspection.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * DTO-форма создания и редактирования диагностического осмотра.
 */
public class CarInspectionForm {

    @NotBlank(message = "Выберите автомобиль")
    private String vin = "";

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inspectionDate = LocalDateTime.now().withSecond(0).withNano(0);

    @NotNull(message = "Укажите показания одометра")
    @Min(value = 0, message = "Показания одометра не могут быть отрицательными")
    private Integer odometerValue = 0;

    @NotBlank(message = "Введите ФИО диагноста")
    @Size(max = 100, message = "ФИО диагноста не может превышать 100 символов")
    private String inspectorFio = "";

    @Size(max = 1000, message = "Заключение не может превышать 1000 символов")
    private String generalVerdict = "";

    public CarInspectionForm() {
    }

    public CarInspectionForm(String vin, LocalDateTime inspectionDate, Integer odometerValue,
                             String inspectorFio, String generalVerdict) {
        this.vin = vin;
        this.inspectionDate = inspectionDate != null ? inspectionDate.withSecond(0).withNano(0) : null;
        this.odometerValue = odometerValue;
        this.inspectorFio = inspectorFio;
        this.generalVerdict = generalVerdict == null ? "" : generalVerdict;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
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
}

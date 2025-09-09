package uz.ordercar.dto.car;

import jakarta.validation.constraints.NotNull;
import uz.ordercar.domain.enums.CarColor;

public class CreateCarRequest {
    @NotNull(message = "Model ID bo'sh bo'lmasligi kerak")
    private Long modelId;

    @NotNull(message = "Rang tanlanishi kerak")
    private CarColor color;

    private String vin;

    @NotNull(message = "Ishlab chiqarilgan yil bo'sh bo'lmasligi kerak")
    private Integer productionYear;

    // Constructors
    public CreateCarRequest() {
    }

    // Getters and Setters
    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public CarColor getColor() {
        return color;
    }

    public void setColor(CarColor color) {
        this.color = color;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public Integer getProductionYear() {
        return productionYear;
    }

    public void setProductionYear(Integer productionYear) {
        this.productionYear = productionYear;
    }
}
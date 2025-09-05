package uz.ordercar.dto.car;

import uz.ordercar.domain.enums.CarColor;
import uz.ordercar.domain.enums.CarStatus;
import uz.ordercar.dto.carmodel.CarModelResponse;

import java.time.LocalDateTime;

public class CarResponse {
    private Long id;
    private CarModelResponse model;
    private CarColor color;
    private String vinNumber;
    private CarStatus status;
    private Integer productionYear;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public CarResponse() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CarModelResponse getModel() { return model; }
    public void setModel(CarModelResponse model) { this.model = model; }

    public CarColor getColor() { return color; }
    public void setColor(CarColor color) { this.color = color; }

    public String getVinNumber() { return vinNumber; }
    public void setVinNumber(String vinNumber) { this.vinNumber = vinNumber; }

    public CarStatus getStatus() { return status; }
    public void setStatus(CarStatus status) { this.status = status; }

    public Integer getProductionYear() { return productionYear; }
    public void setProductionYear(Integer productionYear) { this.productionYear = productionYear; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
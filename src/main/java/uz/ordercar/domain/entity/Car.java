package uz.ordercar.domain.entity;

import jakarta.persistence.*;
import uz.ordercar.domain.common.BaseEntity;
import uz.ordercar.domain.enums.CarColor;
import uz.ordercar.domain.enums.CarStatus;

@Entity
@Table(name = "cars")
public class Car extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private CarModel model;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private CarColor color;

    @Column(name = "vin", unique = true, length = 17)
    private String vin;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CarStatus status = CarStatus.AVAILABLE;

    @Column(name = "production_year", nullable = false)
    private Integer productionYear;

    @OneToOne(mappedBy = "car", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private OrderItem orderItem;

    // Constructors
    public Car() {}

    public Car(CarModel model, CarColor color, String vin, Integer productionYear) {
        this.model = model;
        this.color = color;
        this.vin = vin;
        this.productionYear = productionYear;
    }

    // Getters and Setters
    public CarModel getModel() { return model; }
    public void setModel(CarModel model) { this.model = model; }

    public CarColor getColor() { return color; }
    public void setColor(CarColor color) { this.color = color; }

    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }

    public CarStatus getStatus() { return status; }
    public void setStatus(CarStatus status) { this.status = status; }

    public Integer getProductionYear() { return productionYear; }
    public void setProductionYear(Integer productionYear) { this.productionYear = productionYear; }

    public OrderItem getOrderItem() { return orderItem; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }
}

package uz.ordercar.domain.entity;

import jakarta.persistence.*;
import uz.ordercar.domain.common.BaseEntity;
import uz.ordercar.domain.enums.CarColor;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    private Car car;

    @Enumerated(EnumType.STRING)
    @Column(name = "color", nullable = false)
    private CarColor color;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    // Constructors
    public OrderItem() {}

    public OrderItem(Order order, CarColor color, BigDecimal unitPrice) {
        this.order = order;
        this.color = color;
        this.unitPrice = unitPrice;
    }

    // Getters and Setters
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Car getCar() { return car; }
    public void setCar(Car car) { this.car = car; }

    public CarColor getColor() { return color; }
    public void setColor(CarColor color) { this.color = color; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
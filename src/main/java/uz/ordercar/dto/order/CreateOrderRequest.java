package uz.ordercar.dto.order;

import jakarta.validation.constraints.*;
import uz.ordercar.domain.enums.CarColor;

import java.time.LocalDate;

public class CreateOrderRequest {
    @NotNull(message = "Car model ID bo'sh bo'lmasligi kerak")
    private Long carModelId;

    @NotBlank(message = "Mijoz ismi bo'sh bo'lmasligi kerak")
    @Size(max = 100, message = "Mijoz ismi 100 belgidan oshmasligi kerak")
    private String customerName;

    @NotBlank(message = "Mijoz telefoni bo'sh bo'lmasligi kerak")
    @Size(max = 20, message = "Telefon raqami 20 belgidan oshmasligi kerak")
    private String customerPhone;

    @Email(message = "Email noto'g'ri formatda")
    @Size(max = 100, message = "Email 100 belgidan oshmasligi kerak")
    private String customerEmail;

    @NotNull(message = "Miqdor bo'sh bo'lmasligi kerak")
    @Min(value = 1, message = "Miqdor kamida 1 bo'lishi kerak")
    private Integer quantity;

    @NotNull(message = "Rang tanlanishi kerak")
    private CarColor color;

    @Future(message = "Yetkazib berish sanasi kelajakda bo'lishi kerak")
    private LocalDate deliveryDate;

    @Size(max = 500, message = "Izoh 500 belgidan oshmasligi kerak")
    private String notes;

    // Constructors
    public CreateOrderRequest() {}

    // Getters and Setters
    public Long getCarModelId() { return carModelId; }
    public void setCarModelId(Long carModelId) { this.carModelId = carModelId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public CarColor getColor() { return color; }
    public void setColor(CarColor color) { this.color = color; }

    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

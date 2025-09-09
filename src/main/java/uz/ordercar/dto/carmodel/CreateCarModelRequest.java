package uz.ordercar.dto.carmodel;

import jakarta.validation.constraints.*;
import uz.ordercar.domain.enums.CarCategory;
import java.math.BigDecimal;

public class CreateCarModelRequest {
    @NotBlank(message = "Model nomi bo'sh bo'lmasligi kerak")
    @Size(max = 100, message = "Model nomi 100 belgidan oshmasligi kerak")
    private String name;

    @Size(max = 50, message = "Brend nomi 50 belgidan oshmasligi kerak")
    private String brand;

    @Size(max = 1000, message = "Tavsif 1000 belgidan oshmasligi kerak")
    private String description;

    @NotNull(message = "Kategoriya tanlanishi kerak")
    private CarCategory category;

    @NotNull(message = "Narx bo'sh bo'lmasligi kerak")
    @DecimalMin(value = "0.0", inclusive = false, message = "Narx noldan katta bo'lishi kerak")
    @Digits(integer = 10, fraction = 2, message = "Narx formati noto'g'ri")
    private BigDecimal price;

    // Constructors
    public CreateCarModelRequest() {}

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public CarCategory getCategory() { return category; }
    public void setCategory(CarCategory category) { this.category = category; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
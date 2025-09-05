package uz.ordercar.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import uz.ordercar.domain.enums.UserRole;

public class CreateUserRequest {
    @NotBlank(message = "Username bo'sh bo'lmasligi kerak")
    @Size(min = 3, max = 50, message = "Username 3-50 belgi orasida bo'lishi kerak")
    private String username;

    @NotBlank(message = "Parol bo'sh bo'lmasligi kerak")
    @Size(min = 6, message = "Parol kamida 6 belgi bo'lishi kerak")
    private String password;

    @NotBlank(message = "To'liq ism bo'sh bo'lmasligi kerak")
    @Size(max = 100, message = "To'liq ism 100 belgidan oshmasligi kerak")
    private String fullName;

    @NotBlank(message = "Email bo'sh bo'lmasligi kerak")
    @Email(message = "Email noto'g'ri formatda")
    @Size(max = 100, message = "Email 100 belgidan oshmasligi kerak")
    private String email;

    @Size(max = 20, message = "Telefon raqami 20 belgidan oshmasligi kerak")
    private String phone;

    @NotNull(message = "Rol tanlanishi kerak")
    private UserRole role;

    // Constructors
    public CreateUserRequest() {}

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}
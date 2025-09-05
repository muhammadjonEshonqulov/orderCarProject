package uz.ordercar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.ordercar.domain.enums.UserRole;
import uz.ordercar.dto.common.ApiResponse;
import uz.ordercar.dto.user.CreateUserRequest;
import uz.ordercar.dto.user.UserResponse;
import uz.ordercar.service.UserService;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Foydalanuvchi boshqaruvi API")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    @Operation(summary = "Barcha foydalanuvchilar", description = "Barcha foydalanuvchilar ro'yxatini olish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/page")
    @Operation(summary = "Sahifalangan foydalanuvchilar", description = "Sahifalangan foydalanuvchilar ro'yxati")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(Pageable pageable) {
        Page<UserResponse> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Foydalanuvchi ma'lumotlari", description = "ID bo'yicha foydalanuvchi ma'lumotlarini olish")
    @PreAuthorize("hasRole('ADMIN') or @userService.getUserById(#id).username == authentication.name")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PostMapping
    @Operation(summary = "Yangi foydalanuvchi", description = "Yangi foydalanuvchi yaratish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Foydalanuvchi muvaffaqiyatli yaratildi", user));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Foydalanuvchi yangilash", description = "Foydalanuvchi ma'lumotlarini yangilash")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(@PathVariable Long id,
                                                                @Valid @RequestBody CreateUserRequest request) {
        UserResponse user = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("Foydalanuvchi muvaffaqiyatli yangilandi", user));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Foydalanuvchi o'chirish", description = "Foydalanuvchini tizimdan o'chirish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("Foydalanuvchi muvaffaqiyatli o'chirildi", null));
    }

    @PatchMapping("/{id}/toggle-status")
    @Operation(summary = "Status o'zgartirish", description = "Foydalanuvchi statusini o'zgartirish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> toggleUserStatus(@PathVariable Long id) {
        UserResponse user = userService.toggleUserStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Status muvaffaqiyatli o'zgartirildi", user));
    }

    @GetMapping("/by-role/{role}")
    @Operation(summary = "Rol bo'yicha foydalanuvchilar", description = "Berilgan rolga ega foydalanuvchilar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getUsersByRole(@PathVariable UserRole role) {
        List<UserResponse> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(ApiResponse.success(users));
    }
}

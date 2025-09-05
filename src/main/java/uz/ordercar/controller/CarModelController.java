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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import uz.ordercar.domain.enums.CarCategory;
import uz.ordercar.dto.carmodel.CarModelResponse;
import uz.ordercar.dto.carmodel.CreateCarModelRequest;
import uz.ordercar.dto.common.ApiResponse;
import uz.ordercar.service.CarModelService;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/car-models")
@Tag(name = "Car Models", description = "Avtomobil modellari API")
@SecurityRequirement(name = "bearerAuth")
public class CarModelController {

    @Autowired
    private CarModelService carModelService;

    @GetMapping
    @Operation(summary = "Barcha modellar", description = "Barcha avtomobil modellari ro'yxati")
    public ResponseEntity<ApiResponse<List<CarModelResponse>>> getAllCarModels() {
        List<CarModelResponse> carModels = carModelService.getAllCarModels();
        return ResponseEntity.ok(ApiResponse.success(carModels));
    }

    @GetMapping("/page")
    @Operation(summary = "Sahifalangan modellar", description = "Sahifalangan avtomobil modellari")
    public ResponseEntity<ApiResponse<Page<CarModelResponse>>> getAllCarModels(Pageable pageable) {
        Page<CarModelResponse> carModels = carModelService.getAllCarModels(pageable);
        return ResponseEntity.ok(ApiResponse.success(carModels));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Model ma'lumotlari", description = "ID bo'yicha model ma'lumotlarini olish")
    public ResponseEntity<ApiResponse<CarModelResponse>> getCarModelById(@PathVariable Long id) {
        CarModelResponse carModel = carModelService.getCarModelById(id);
        return ResponseEntity.ok(ApiResponse.success(carModel));
    }

    @PostMapping
    @Operation(summary = "Yangi model", description = "Yangi avtomobil modeli yaratish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CarModelResponse>> createCarModel(@Valid @RequestBody CreateCarModelRequest request) {
        CarModelResponse carModel = carModelService.createCarModel(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Model muvaffaqiyatli yaratildi", carModel));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Model yangilash", description = "Model ma'lumotlarini yangilash")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CarModelResponse>> updateCarModel(@PathVariable Long id,
                                                                        @Valid @RequestBody CreateCarModelRequest request) {
        CarModelResponse carModel = carModelService.updateCarModel(id, request);
        return ResponseEntity.ok(ApiResponse.success("Model muvaffaqiyatli yangilandi", carModel));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Model o'chirish", description = "Avtomobil modelini o'chirish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCarModel(@PathVariable Long id) {
        carModelService.deleteCarModel(id);
        return ResponseEntity.ok(ApiResponse.success("Model muvaffaqiyatli o'chirildi", null));
    }

    @PatchMapping("/{id}/toggle-status")
    @Operation(summary = "Status o'zgartirish", description = "Model statusini o'zgartirish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CarModelResponse>> toggleCarModelStatus(@PathVariable Long id) {
        CarModelResponse carModel = carModelService.toggleCarModelStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Status muvaffaqiyatli o'zgartirildi", carModel));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Kategoriya bo'yicha modellar", description = "Berilgan kategoriyaga oid modellar")
    public ResponseEntity<ApiResponse<List<CarModelResponse>>> getCarModelsByCategory(@PathVariable CarCategory category) {
        List<CarModelResponse> carModels = carModelService.getCarModelsByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(carModels));
    }

    @GetMapping("/active")
    @Operation(summary = "Faol modellar", description = "Faqat faol modellar ro'yxati")
    public ResponseEntity<ApiResponse<List<CarModelResponse>>> getActiveCarModels() {
        List<CarModelResponse> carModels = carModelService.getActiveCarModels();
        return ResponseEntity.ok(ApiResponse.success(carModels));
    }

    @GetMapping("/search")
    @Operation(summary = "Model qidirish", description = "Filtr bo'yicha modellarni qidirish")
    public ResponseEntity<ApiResponse<List<CarModelResponse>>> searchCarModels(
            @RequestParam(required = false) CarCategory category,
            @RequestParam(required = false) Boolean active) {
        List<CarModelResponse> carModels = carModelService.searchCarModels(category, active);
        return ResponseEntity.ok(ApiResponse.success(carModels));
    }
}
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
import uz.ordercar.domain.enums.CarColor;
import uz.ordercar.domain.enums.CarStatus;
import uz.ordercar.dto.car.CreateCarRequest;
import uz.ordercar.dto.car.CarResponse;
import uz.ordercar.dto.common.ApiResponse;
import uz.ordercar.service.CarService;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/cars")
@Tag(name = "Cars", description = "Avtomobillar API")
@SecurityRequirement(name = "bearerAuth")
public class CarController {

    @Autowired
    private CarService carService;

    @GetMapping
    @Operation(summary = "Barcha avtomobillar", description = "Ombordagi barcha avtomobillar")
    public ResponseEntity<ApiResponse<List<CarResponse>>> getAllCars() {
        List<CarResponse> cars = carService.getAllCars();
        return ResponseEntity.ok(ApiResponse.success(cars));
    }

    @GetMapping("/page")
    @Operation(summary = "Sahifalangan avtomobillar", description = "Sahifalangan avtomobillar ro'yxati")
    public ResponseEntity<ApiResponse<Page<CarResponse>>> getAllCars(Pageable pageable) {
        Page<CarResponse> cars = carService.getAllCars(pageable);
        return ResponseEntity.ok(ApiResponse.success(cars));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Avtomobil ma'lumotlari", description = "ID bo'yicha avtomobil ma'lumotlari")
    public ResponseEntity<ApiResponse<CarResponse>> getCarById(@PathVariable Long id) {
        CarResponse car = carService.getCarById(id);
        return ResponseEntity.ok(ApiResponse.success(car));
    }

    @PostMapping
    @Operation(summary = "Yangi avtomobil", description = "Omborga yangi avtomobil qo'shish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CarResponse>> createCar(@Valid @RequestBody CreateCarRequest request) {
        CarResponse car = carService.createCar(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Avtomobil muvaffaqiyatli qo'shildi", car));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Avtomobil yangilash", description = "Avtomobil ma'lumotlarini yangilash")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CarResponse>> updateCar(@PathVariable Long id,
                                                              @Valid @RequestBody CreateCarRequest request) {
        CarResponse car = carService.updateCar(id, request);
        return ResponseEntity.ok(ApiResponse.success("Avtomobil muvaffaqiyatli yangilandi", car));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Avtomobil o'chirish", description = "Avtomobilni ombordan o'chirish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return ResponseEntity.ok(ApiResponse.success("Avtomobil muvaffaqiyatli o'chirildi", null));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Status yangilash", description = "Avtomobil statusini o'zgartirish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ApiResponse<CarResponse>> updateCarStatus(@PathVariable Long id,
                                                                    @RequestParam CarStatus status) {
        CarResponse car = carService.updateCarStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Status muvaffaqiyatli o'zgartirildi", car));
    }

    @GetMapping("/search")
    @Operation(summary = "Avtomobil qidirish", description = "Filtr bo'yicha avtomobillarni qidirish")
    public ResponseEntity<ApiResponse<List<CarResponse>>> searchCars(
            @RequestParam(required = false) Long modelId,
            @RequestParam(required = false) CarColor color,
            @RequestParam(required = false) CarStatus status,
            @RequestParam(required = false) Integer productionYear) {
        List<CarResponse> cars = carService.searchCars(modelId, color, status, productionYear);
        return ResponseEntity.ok(ApiResponse.success(cars));
    }

    @GetMapping("/available")
    @Operation(summary = "Mavjud avtomobillar", description = "Faqat mavjud avtomobillar")
    public ResponseEntity<ApiResponse<List<CarResponse>>> getAvailableCars() {
        List<CarResponse> cars = carService.getAvailableCars();
        return ResponseEntity.ok(ApiResponse.success(cars));
    }

    @GetMapping("/model/{modelId}")
    @Operation(summary = "Model bo'yicha", description = "Berilgan modelga oid avtomobillar")
    public ResponseEntity<ApiResponse<List<CarResponse>>> getCarsByModel(@PathVariable Long modelId) {
        List<CarResponse> cars = carService.getCarsByModel(modelId);
        return ResponseEntity.ok(ApiResponse.success(cars));
    }
}
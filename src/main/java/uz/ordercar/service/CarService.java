package uz.ordercar.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.ordercar.domain.entity.Car;
import uz.ordercar.domain.entity.CarModel;
import uz.ordercar.domain.enums.CarColor;
import uz.ordercar.domain.enums.CarStatus;
import uz.ordercar.dto.car.CreateCarRequest;
import uz.ordercar.dto.car.CarResponse;
import uz.ordercar.exception.BusinessException;
import uz.ordercar.mapper.CarMapper;
import uz.ordercar.repository.CarModelRepository;
import uz.ordercar.repository.CarRepository;

import java.util.List;

@Service
@Transactional
public class CarService {

    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final CarMapper carMapper;

    @Autowired
    public CarService(CarRepository carRepository,
                      CarModelRepository carModelRepository,
                      CarMapper carMapper) {
        this.carRepository = carRepository;
        this.carModelRepository = carModelRepository;
        this.carMapper = carMapper;
    }

    @Transactional(readOnly = true)
    public List<CarResponse> getAllCars() {
        List<Car> cars = carRepository.findAllActive();
        return carMapper.toResponseList(cars);
    }

    @Transactional(readOnly = true)
    public Page<CarResponse> getAllCars(Pageable pageable) {
        Page<Car> cars = carRepository.findAll(pageable);
        return cars.map(carMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CarResponse getCarById(Long id) {
        Car car = carRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil topilmadi: " + id));
        return carMapper.toResponse(car);
    }

    @Transactional(readOnly = true)
    public List<CarResponse> getCarsByModel(Long modelId) {
        CarModel carModel = carModelRepository.findActiveById(modelId)
                .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + modelId));

        List<Car> cars = carRepository.findByModel(carModel);
        return carMapper.toResponseList(cars);
    }

    @Transactional(readOnly = true)
    public List<CarResponse> getAvailableCars() {
        List<Car> cars = carRepository.findByStatus(CarStatus.AVAILABLE);
        return carMapper.toResponseList(cars);
    }

    public CarResponse createCar(CreateCarRequest request) {
        validateCreateCarRequest(request);

        CarModel carModel = carModelRepository.findActiveById(request.getModelId())
                .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + request.getModelId()));

        Car car = carMapper.toEntity(request);
        car.setModel(carModel);

        // Generate VIN number if not provided
        if (request.getVinNumber() == null || request.getVinNumber().trim().isEmpty()) {
            car.setVinNumber(generateVinNumber());
        }

        Car savedCar = carRepository.save(car);
        return carMapper.toResponse(savedCar);
    }

    public CarResponse updateCar(Long id, CreateCarRequest request) {
        Car existingCar = carRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil topilmadi: " + id));

        validateUpdateCarRequest(request, id);

        if (!existingCar.getModel().getId().equals(request.getModelId())) {
            CarModel newCarModel = carModelRepository.findActiveById(request.getModelId())
                    .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + request.getModelId()));
            existingCar.setModel(newCarModel);
        }

        carMapper.updateEntityFromRequest(request, existingCar);
        Car updatedCar = carRepository.save(existingCar);
        return carMapper.toResponse(updatedCar);
    }

    public void deleteCar(Long id) {
        Car car = carRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil topilmadi: " + id));

        if (car.getStatus() == CarStatus.SOLD || car.getStatus() == CarStatus.RESERVED) {
            throw new BusinessException("Sotilgan yoki band qilingan avtomobilni o'chirib bo'lmaydi");
        }

        car.setDeleted(true);
        carRepository.save(car);
    }

    public CarResponse updateCarStatus(Long id, CarStatus status) {
        Car car = carRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil topilmadi: " + id));

        car.setStatus(status);
        Car updatedCar = carRepository.save(car);
        return carMapper.toResponse(updatedCar);
    }

    @Transactional(readOnly = true)
    public List<CarResponse> searchCars(Long modelId, CarColor color, CarStatus status, Integer productionYear) {
        List<Car> cars = carRepository.findWithFilters(modelId, color, status, productionYear);
        return carMapper.toResponseList(cars);
    }

    private String generateVinNumber() {
        String prefix = "VIN";
        String timestamp = String.valueOf(System.currentTimeMillis());
        String vinNumber;

        do {
            vinNumber = prefix + timestamp.substring(timestamp.length() - 10);
            timestamp = String.valueOf(System.currentTimeMillis());
        } while (carRepository.existsByVinNumber(vinNumber));

        return vinNumber;
    }

    private void validateCreateCarRequest(CreateCarRequest request) {
        if (request.getVinNumber() != null && !request.getVinNumber().trim().isEmpty()) {
            if (carRepository.existsByVinNumber(request.getVinNumber())) {
                throw new BusinessException("Bu VIN raqam allaqachon mavjud: " + request.getVinNumber());
            }
        }
    }

    private void validateUpdateCarRequest(CreateCarRequest request, Long carId) {
        if (request.getVinNumber() != null && !request.getVinNumber().trim().isEmpty()) {
            carRepository.findByVinNumber(request.getVinNumber())
                    .ifPresent(car -> {
                        if (!car.getId().equals(carId)) {
                            throw new BusinessException("Bu VIN raqam allaqachon mavjud: " + request.getVinNumber());
                        }
                    });
        }
    }
}

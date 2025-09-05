package uz.ordercar.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.ordercar.domain.entity.CarModel;
import uz.ordercar.domain.enums.CarCategory;
import uz.ordercar.domain.enums.CarStatus;
import uz.ordercar.dto.carmodel.CreateCarModelRequest;
import uz.ordercar.dto.carmodel.CarModelResponse;
import uz.ordercar.exception.BusinessException;
import uz.ordercar.mapper.CarModelMapper;
import uz.ordercar.repository.CarModelRepository;
import uz.ordercar.repository.CarRepository;

import java.util.List;

@Service
@Transactional
public class CarModelService {

    private final CarModelRepository carModelRepository;
    private final CarRepository carRepository;
    private final CarModelMapper carModelMapper;

    @Autowired
    public CarModelService(CarModelRepository carModelRepository,
                           CarRepository carRepository,
                           CarModelMapper carModelMapper) {
        this.carModelRepository = carModelRepository;
        this.carRepository = carRepository;
        this.carModelMapper = carModelMapper;
    }

    @Transactional(readOnly = true)
    public List<CarModelResponse> getAllCarModels() {
        List<CarModel> carModels = carModelRepository.findAllActive();
        return carModels.stream()
                .map(this::enrichCarModelResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<CarModelResponse> getAllCarModels(Pageable pageable) {
        Page<CarModel> carModels = carModelRepository.findAll(pageable);
        return carModels.map(this::enrichCarModelResponse);
    }

    @Transactional(readOnly = true)
    public CarModelResponse getCarModelById(Long id) {
        CarModel carModel = carModelRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + id));
        return enrichCarModelResponse(carModel);
    }

    @Transactional(readOnly = true)
    public List<CarModelResponse> getCarModelsByCategory(CarCategory category) {
        List<CarModel> carModels = carModelRepository.findByCategory(category);
        return carModels.stream()
                .map(this::enrichCarModelResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CarModelResponse> getActiveCarModels() {
        List<CarModel> carModels = carModelRepository.findByActive(true);
        return carModels.stream()
                .map(this::enrichCarModelResponse)
                .toList();
    }

    public CarModelResponse createCarModel(CreateCarModelRequest request) {
        validateCreateCarModelRequest(request);

        CarModel carModel = carModelMapper.toEntity(request);
        CarModel savedCarModel = carModelRepository.save(carModel);
        return enrichCarModelResponse(savedCarModel);
    }

    public CarModelResponse updateCarModel(Long id, CreateCarModelRequest request) {
        CarModel existingCarModel = carModelRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + id));

        validateUpdateCarModelRequest(request, id);

        carModelMapper.updateEntityFromRequest(request, existingCarModel);
        CarModel updatedCarModel = carModelRepository.save(existingCarModel);
        return enrichCarModelResponse(updatedCarModel);
    }

    public void deleteCarModel(Long id) {
        CarModel carModel = carModelRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + id));

        long carsCount = carRepository.countByModel(carModel);
        if (carsCount > 0) {
            throw new BusinessException("Bu modelga tegishli avtomobillar mavjud. Avval ularni o'chiring.");
        }

        carModel.setDeleted(true);
        carModel.setActive(false);
        carModelRepository.save(carModel);
    }

    public CarModelResponse toggleCarModelStatus(Long id) {
        CarModel carModel = carModelRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + id));

        carModel.setActive(!carModel.isActive());
        CarModel updatedCarModel = carModelRepository.save(carModel);
        return enrichCarModelResponse(updatedCarModel);
    }

    @Transactional(readOnly = true)
    public List<CarModelResponse> searchCarModels(CarCategory category, Boolean active) {
        List<CarModel> carModels = carModelRepository.findWithFilters(category, active);
        return carModels.stream()
                .map(this::enrichCarModelResponse)
                .toList();
    }

    private CarModelResponse enrichCarModelResponse(CarModel carModel) {
        CarModelResponse response = carModelMapper.toResponse(carModel);

        // Add statistics
        long totalCars = carRepository.countByModel(carModel);
        long availableCars = carRepository.countByModelAndStatus(carModel, CarStatus.AVAILABLE);

        response.setTotalCars(totalCars);
        response.setAvailableCars(availableCars);

        return response;
    }

    private void validateCreateCarModelRequest(CreateCarModelRequest request) {
        if (carModelRepository.existsByName(request.getName())) {
            throw new BusinessException("Bu nom bilan model allaqachon mavjud: " + request.getName());
        }
    }

    private void validateUpdateCarModelRequest(CreateCarModelRequest request, Long carModelId) {
        carModelRepository.findByName(request.getName())
                .ifPresent(carModel -> {
                    if (!carModel.getId().equals(carModelId)) {
                        throw new BusinessException("Bu nom bilan model allaqachon mavjud: " + request.getName());
                    }
                });
    }
}

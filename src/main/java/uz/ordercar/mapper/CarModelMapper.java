package uz.ordercar.mapper;

import org.springframework.stereotype.Component;
import uz.ordercar.domain.entity.CarModel;
import uz.ordercar.dto.carmodel.CreateCarModelRequest;
import uz.ordercar.dto.carmodel.CarModelResponse;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CarModelMapper {

    public CarModelResponse toResponse(CarModel carModel) {
        if (carModel == null) {
            return null;
        }

        CarModelResponse response = new CarModelResponse();
        response.setId(carModel.getId());
        response.setName(carModel.getName());
        response.setBrand(carModel.getBrand());
        response.setDescription(carModel.getDescription());
        response.setCategory(carModel.getCategory());
        response.setPrice(carModel.getPrice());
        response.setActive(carModel.isActive());
        response.setCreatedAt(carModel.getCreatedAt());
        response.setUpdatedAt(carModel.getUpdatedAt());

        return response;
    }

    public List<CarModelResponse> toResponseList(List<CarModel> carModels) {
        if (carModels == null) {
            return null;
        }
        return carModels.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CarModel toEntity(CreateCarModelRequest request) {
        if (request == null) {
            return null;
        }

        CarModel carModel = new CarModel();
        carModel.setName(request.getName());
        carModel.setBrand(request.getBrand());
        carModel.setDescription(request.getDescription());
        carModel.setCategory(request.getCategory());
        carModel.setPrice(request.getPrice());
        carModel.setActive(true);

        return carModel;
    }

    public void updateEntityFromRequest(CreateCarModelRequest request, CarModel carModel) {
        if (request == null || carModel == null) {
            return;
        }

        carModel.setName(request.getName());
        carModel.setBrand(request.getBrand());
        carModel.setDescription(request.getDescription());
        carModel.setCategory(request.getCategory());
        carModel.setPrice(request.getPrice());
    }
}
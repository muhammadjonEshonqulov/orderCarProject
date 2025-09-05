package uz.ordercar.mapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import uz.ordercar.domain.entity.Car;
import uz.ordercar.dto.car.CreateCarRequest;
import uz.ordercar.dto.car.CarResponse;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CarMapper {

    @Autowired
    private CarModelMapper carModelMapper;

    public CarResponse toResponse(Car car) {
        if (car == null) {
            return null;
        }

        CarResponse response = new CarResponse();
        response.setId(car.getId());
        response.setColor(car.getColor());
        response.setVinNumber(car.getVinNumber());
        response.setStatus(car.getStatus());
        response.setProductionYear(car.getProductionYear());
        response.setCreatedAt(car.getCreatedAt());
        response.setUpdatedAt(car.getUpdatedAt());

        if (car.getModel() != null) {
            response.setModel(carModelMapper.toResponse(car.getModel()));
        }

        return response;
    }

    public List<CarResponse> toResponseList(List<Car> cars) {
        if (cars == null) {
            return null;
        }
        return cars.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Car toEntity(CreateCarRequest request) {
        if (request == null) {
            return null;
        }

        Car car = new Car();
        car.setColor(request.getColor());
        car.setVinNumber(request.getVinNumber());
        car.setProductionYear(request.getProductionYear());

        return car;
    }

    public void updateEntityFromRequest(CreateCarRequest request, Car car) {
        if (request == null || car == null) {
            return;
        }

        car.setColor(request.getColor());
        car.setVinNumber(request.getVinNumber());
        car.setProductionYear(request.getProductionYear());
    }
}
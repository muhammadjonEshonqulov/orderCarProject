package uz.ordercar.mapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import uz.ordercar.domain.entity.Order;
import uz.ordercar.dto.order.CreateOrderRequest;
import uz.ordercar.dto.order.OrderResponse;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    @Autowired
    private CarModelMapper carModelMapper;

    @Autowired
    private UserMapper userMapper;

    public OrderResponse toResponse(Order order) {
        if (order == null) {
            return null;
        }

        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setCustomerName(order.getCustomerName());
        response.setCustomerPhone(order.getCustomerPhone());
        response.setCustomerEmail(order.getCustomerEmail());
        response.setQuantity(order.getQuantity());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setDeliveryDate(order.getDeliveryDate());
        response.setNotes(order.getNotes());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        if (order.getCarModel() != null) {
            response.setCarModel(carModelMapper.toResponse(order.getCarModel()));
        }

        if (order.getCreatedBy() != null) {
            response.setCreatedBy(userMapper.toResponse(order.getCreatedBy()));
        }

        return response;
    }

    public List<OrderResponse> toResponseList(List<Order> orders) {
        if (orders == null) {
            return null;
        }
        return orders.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public Order toEntity(CreateOrderRequest request) {
        if (request == null) {
            return null;
        }

        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setQuantity(request.getQuantity());
        order.setDeliveryDate(request.getDeliveryDate());
        order.setNotes(request.getNotes());

        return order;
    }

    public void updateEntityFromRequest(CreateOrderRequest request, Order order) {
        if (request == null || order == null) {
            return;
        }

        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setQuantity(request.getQuantity());
        order.setDeliveryDate(request.getDeliveryDate());
        order.setNotes(request.getNotes());
    }
}
package uz.ordercar.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.ordercar.domain.entity.*;
import uz.ordercar.domain.enums.CarStatus;
import uz.ordercar.domain.enums.OrderStatus;
import uz.ordercar.dto.order.CreateOrderRequest;
import uz.ordercar.dto.order.OrderResponse;
import uz.ordercar.exception.BusinessException;
import uz.ordercar.mapper.OrderMapper;
import uz.ordercar.repository.*;
import uz.ordercar.security.SecurityUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CarModelRepository carModelRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CarModelRepository carModelRepository,
                        CarRepository carRepository,
                        UserRepository userRepository,
                        OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.carModelRepository = carModelRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
        this.orderMapper = orderMapper;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        List<Order> orders = orderRepository.findAllActive();
        return orderMapper.toResponseList(orders);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(orderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Buyurtma topilmadi: " + id));
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new BusinessException("Buyurtma topilmadi: " + orderNumber));
        return orderMapper.toResponse(order);
    }

    public OrderResponse createOrder(CreateOrderRequest request) {
        validateCreateOrderRequest(request);

        CarModel carModel = carModelRepository.findActiveById(request.getCarModelId())
                .orElseThrow(() -> new BusinessException("Avtomobil modeli topilmadi: " + request.getCarModelId()));

        User currentUser = getCurrentUser();

        // Check car availability
        List<Car> availableCars = carRepository.findAvailableCarsByModelAndColor(
                carModel, request.getColor(), CarStatus.AVAILABLE);

        if (availableCars.size() < request.getQuantity()) {
            throw new BusinessException("Yetarli miqdorda avtomobil mavjud emas. Mavjud: " + availableCars.size());
        }

        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCarModel(carModel);
        order.setCreatedBy(currentUser);
        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(carModel.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        order.setDeliveryDate(request.getDeliveryDate());
        order.setNotes(request.getNotes());
        order.setStatus(OrderStatus.YANGI);

        Order savedOrder = orderRepository.save(order);

        // Create order items and reserve cars
        for (int i = 0; i < request.getQuantity(); i++) {
            Car car = availableCars.get(i);
            car.setStatus(CarStatus.RESERVED);
            carRepository.save(car);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setCar(car);
            orderItem.setColor(request.getColor());
            orderItem.setUnitPrice(carModel.getPrice());
            orderItemRepository.save(orderItem);
        }

        return orderMapper.toResponse(savedOrder);
    }

    public OrderResponse updateOrderStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Buyurtma topilmadi: " + id));

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(status);

        // Handle car status changes based on order status
        List<OrderItem> orderItems = orderItemRepository.findByOrder(order);

        switch (status) {
            case YETKAZILDI -> {
                orderItems.forEach(item -> {
                    if (item.getCar() != null) {
                        item.getCar().setStatus(CarStatus.SOLD);
                        carRepository.save(item.getCar());
                    }
                });
            }
            case BEKOR_QILINDI -> {
                orderItems.forEach(item -> {
                    if (item.getCar() != null) {
                        item.getCar().setStatus(CarStatus.AVAILABLE);
                        carRepository.save(item.getCar());
                    }
                });
            }
        }

        Order updatedOrder = orderRepository.save(order);
        return orderMapper.toResponse(updatedOrder);
    }

    public void deleteOrder(Long id) {
        Order order = orderRepository.findActiveById(id)
                .orElseThrow(() -> new BusinessException("Buyurtma topilmadi: " + id));

        if (order.getStatus() == OrderStatus.YETKAZILDI) {
            throw new BusinessException("Yetkazilgan buyurtmani o'chirib bo'lmaydi");
        }

        // Release reserved cars
        List<OrderItem> orderItems = orderItemRepository.findByOrder(order);
        orderItems.forEach(item -> {
            if (item.getCar() != null) {
                item.getCar().setStatus(CarStatus.AVAILABLE);
                carRepository.save(item.getCar());
            }
            item.setDeleted(true);
            orderItemRepository.save(item);
        });

        order.setDeleted(true);
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> searchOrders(OrderStatus status, Long modelId,
                                            LocalDateTime startDate, LocalDateTime endDate) {
        List<Order> orders = orderRepository.findWithFilters(status, modelId, startDate, endDate);
        return orderMapper.toResponseList(orders);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        List<Order> orders = orderRepository.findByStatus(status);
        return orderMapper.toResponseList(orders);
    }

    private String generateOrderNumber() {
        String prefix = "ORD";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomSuffix = String.format("%04d", new Random().nextInt(10000));

        String orderNumber;
        do {
            orderNumber = prefix + timestamp + randomSuffix;
            randomSuffix = String.format("%04d", new Random().nextInt(10000));
        } while (orderRepository.existsByOrderNumber(orderNumber));

        return orderNumber;
    }

    private User getCurrentUser() {
        String username = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new BusinessException("Foydalanuvchi topilmadi"));

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("Foydalanuvchi topilmadi: " + username));
    }

    private void validateCreateOrderRequest(CreateOrderRequest request) {
        if (request.getQuantity() <= 0) {
            throw new BusinessException("Miqdor noldan katta bo'lishi kerak");
        }

        if (request.getDeliveryDate() != null && request.getDeliveryDate().isBefore(java.time.LocalDate.now())) {
            throw new BusinessException("Yetkazib berish sanasi bugungi kundan keyin bo'lishi kerak");
        }
    }
}
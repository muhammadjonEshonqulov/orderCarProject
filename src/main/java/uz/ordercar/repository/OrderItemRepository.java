package uz.ordercar.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.ordercar.domain.entity.Order;
import uz.ordercar.domain.entity.OrderItem;
import uz.ordercar.repository.common.BaseRepository;

import java.util.List;

@Repository
public interface OrderItemRepository extends BaseRepository<OrderItem, Long> {

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order = :order AND oi.deleted = false")
    List<OrderItem> findByOrder(@Param("order") Order order);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId AND oi.deleted = false")
    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);

    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.order = :order AND oi.deleted = false")
    long countByOrder(@Param("order") Order order);
}
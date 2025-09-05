package uz.ordercar.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.ordercar.domain.entity.Order;
import uz.ordercar.domain.entity.User;
import uz.ordercar.domain.enums.OrderStatus;
import uz.ordercar.repository.common.BaseRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends BaseRepository<Order, Long> {

    @Query("SELECT o FROM Order o WHERE o.orderNumber = :orderNumber AND o.deleted = false")
    Optional<Order> findByOrderNumber(@Param("orderNumber") String orderNumber);

    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.deleted = false ORDER BY o.createdAt DESC")
    List<Order> findByStatus(@Param("status") OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.createdBy = :user AND o.deleted = false ORDER BY o.createdAt DESC")
    List<Order> findByCreatedBy(@Param("user") User user);

    @Query("SELECT o FROM Order o WHERE o.deliveryDate = :deliveryDate AND o.deleted = false")
    List<Order> findByDeliveryDate(@Param("deliveryDate") LocalDate deliveryDate);

    @Query("SELECT o FROM Order o WHERE o.deliveryDate BETWEEN :startDate AND :endDate AND o.deleted = false")
    List<Order> findByDeliveryDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT o FROM Order o WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate AND o.deleted = false")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("""
    SELECT o FROM Order o 
    WHERE (:status IS NULL OR o.status = :status)
    AND (:modelId IS NULL OR o.carModel.id = :modelId)
    AND (CAST(:startDate AS timestamp) IS NULL OR o.createdAt >= CAST(:startDate AS timestamp))
    AND (CAST(:endDate AS timestamp) IS NULL OR o.createdAt <= CAST(:endDate AS timestamp))
    AND o.deleted = false
    ORDER BY o.createdAt DESC
    """)
    List<Order> findWithFilters(@Param("status") OrderStatus status, @Param("modelId") Long modelId,
                                @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status AND o.deleted = false")
    long countByStatus(@Param("status") OrderStatus status);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate AND o.deleted = false")
    long countByPeriod(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT CASE WHEN COUNT(o) > 0 THEN true ELSE false END FROM Order o WHERE o.orderNumber = :orderNumber AND o.deleted = false")
    boolean existsByOrderNumber(@Param("orderNumber") String orderNumber);

    // Statistics queries
    @Query("""
        SELECT o.carModel.name, COUNT(o), SUM(o.quantity), SUM(o.totalAmount)
        FROM Order o 
        WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate 
        AND o.status = 'YETKAZILDI' AND o.deleted = false
        GROUP BY o.carModel.id, o.carModel.name
        ORDER BY COUNT(o) DESC
        """)
    List<Object[]> getOrderStatisticsByModel(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("""
        SELECT YEAR(o.createdAt), MONTH(o.createdAt), COUNT(o), SUM(o.quantity), SUM(o.totalAmount)
        FROM Order o 
        WHERE o.createdAt >= :startDate AND o.createdAt <= :endDate 
        AND o.status = 'YETKAZILDI' AND o.deleted = false
        GROUP BY YEAR(o.createdAt), MONTH(o.createdAt)
        ORDER BY YEAR(o.createdAt), MONTH(o.createdAt)
        """)
    List<Object[]> getMonthlyStatistics(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}

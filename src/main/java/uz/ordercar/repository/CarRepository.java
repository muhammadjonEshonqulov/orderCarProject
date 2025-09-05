package uz.ordercar.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.ordercar.domain.entity.Car;
import uz.ordercar.domain.entity.CarModel;
import uz.ordercar.domain.enums.CarColor;
import uz.ordercar.domain.enums.CarStatus;
import uz.ordercar.repository.common.BaseRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends BaseRepository<Car, Long> {

    @Query("SELECT c FROM Car c WHERE c.vinNumber = :vinNumber AND c.deleted = false")
    Optional<Car> findByVinNumber(@Param("vinNumber") String vinNumber);

    @Query("SELECT c FROM Car c WHERE c.model = :model AND c.deleted = false")
    List<Car> findByModel(@Param("model") CarModel model);

    @Query("SELECT c FROM Car c WHERE c.color = :color AND c.deleted = false")
    List<Car> findByColor(@Param("color") CarColor color);

    @Query("SELECT c FROM Car c WHERE c.status = :status AND c.deleted = false")
    List<Car> findByStatus(@Param("status") CarStatus status);

    @Query("SELECT c FROM Car c WHERE c.model = :model AND c.status = :status AND c.deleted = false")
    List<Car> findByModelAndStatus(@Param("model") CarModel model, @Param("status") CarStatus status);

    @Query("SELECT c FROM Car c WHERE c.model = :model AND c.color = :color AND c.status = :status AND c.deleted = false")
    List<Car> findAvailableCarsByModelAndColor(@Param("model") CarModel model, @Param("color") CarColor color, @Param("status") CarStatus status);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.model = :model AND c.deleted = false")
    long countByModel(@Param("model") CarModel model);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.model = :model AND c.status = :status AND c.deleted = false")
    long countByModelAndStatus(@Param("model") CarModel model, @Param("status") CarStatus status);

    @Query("""
        SELECT c FROM Car c 
        WHERE (:modelId IS NULL OR c.model.id = :modelId)
        AND (:color IS NULL OR c.color = :color)
        AND (:status IS NULL OR c.status = :status)
        AND (:productionYear IS NULL OR c.productionYear = :productionYear)
        AND c.deleted = false
        ORDER BY c.createdAt DESC
        """)
    List<Car> findWithFilters(@Param("modelId") Long modelId, @Param("color") CarColor color,
                              @Param("status") CarStatus status, @Param("productionYear") Integer productionYear);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Car c WHERE c.vinNumber = :vinNumber AND c.deleted = false")
    boolean existsByVinNumber(@Param("vinNumber") String vinNumber);
}
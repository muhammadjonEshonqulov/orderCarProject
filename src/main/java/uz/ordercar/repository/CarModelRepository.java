package uz.ordercar.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uz.ordercar.domain.entity.CarModel;
import uz.ordercar.domain.enums.CarCategory;
import uz.ordercar.repository.common.BaseRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarModelRepository extends BaseRepository<CarModel, Long> {

    @Query("SELECT cm FROM CarModel cm WHERE cm.name = :name AND cm.deleted = false")
    Optional<CarModel> findByName(@Param("name") String name);

    @Query("SELECT cm FROM CarModel cm WHERE cm.category = :category AND cm.deleted = false AND cm.active = true")
    List<CarModel> findByCategory(@Param("category") CarCategory category);

    @Query("SELECT cm FROM CarModel cm WHERE cm.active = :active AND cm.deleted = false")
    List<CarModel> findByActive(@Param("active") boolean active);

    @Query("SELECT CASE WHEN COUNT(cm) > 0 THEN true ELSE false END FROM CarModel cm WHERE cm.name = :name AND cm.deleted = false")
    boolean existsByName(@Param("name") String name);

    @Query("""
        SELECT cm FROM CarModel cm 
        WHERE (:category IS NULL OR cm.category = :category)
        AND (:active IS NULL OR cm.active = :active)
        AND cm.deleted = false
        ORDER BY cm.name ASC
        """)
    List<CarModel> findWithFilters(@Param("category") CarCategory category, @Param("active") Boolean active);
}
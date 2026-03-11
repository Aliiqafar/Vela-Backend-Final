package com.example.velabackend.repository;

import com.example.velabackend.entity.RentalEntity;
import com.example.velabackend.enums.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<RentalEntity, Long> {
    @Query("SELECT COUNT(r) > 0 FROM RentalEntity r " +
            "WHERE r.product.id = :productId " +
            "AND r.status NOT IN (com.example.velabackend.enums.RentalStatus.CANCELLED) " +
            "AND (:startDate < r.endDate AND :endDate > r.startDate)")
    boolean existsOverlappingRental(@Param("productId") Long productId,
                                    @Param("startDate") LocalDateTime startDate,
                                    @Param("endDate") LocalDateTime endDate);

    List<RentalEntity> findAllByCustomerId(Long customerId);

    List<RentalEntity> findAllByProductId(Long productId);

    List<RentalEntity> findAllByProductStoreId(Long storeId);

    List<RentalEntity> findAllByStatusAndEndDateBeforeAndReminderSentFalse(RentalStatus status, LocalDateTime dateTime);

    boolean existsByProductIdAndStatusIn(Long productId, List<RentalStatus> statuses);
}

package com.example.velabackend.repository;

import com.example.velabackend.entity.FavoriteEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<FavoriteEntity, Long> {

    List<FavoriteEntity> findAllByUserId(Long userId);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    Optional<FavoriteEntity> findByUserIdAndProductId(Long userId, Long productId);

    @Modifying
    @Transactional
    @Query("DELETE FROM FavoriteEntity f WHERE f.user.id = :userId AND f.product.id = :productId")
    void deleteByUserIdAndProductId(Long userId, Long productId);

}

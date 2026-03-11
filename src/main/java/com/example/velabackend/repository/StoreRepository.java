package com.example.velabackend.repository;

import com.example.velabackend.entity.StoreEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<StoreEntity, Long> {

    Optional<StoreEntity> findByName(String name);

    List<StoreEntity> findAllByActiveTrue();

    boolean existsByEmail(String email);

    Optional<StoreEntity> findByPhoneNumber(String phoneNumber);


    Optional<StoreEntity> findByVendorUserId(Long userId);

    List<StoreEntity> findAllByVendorId(Long vendorId);

    Page<StoreEntity> findAllByActiveTrue(Pageable pageable);
}

package com.example.velabackend.repository;

import com.example.velabackend.entity.VendorEntity;
import com.example.velabackend.enums.VendorStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VendorRepository extends JpaRepository<VendorEntity, Long> {

    Optional<VendorEntity> findByUserId(Long userId);

    boolean existsByTaxNumber(String taxNumber);

    List<VendorEntity> findAllByStatus(VendorStatus status);

    @Query("SELECT v FROM VendorEntity v WHERE " +
            "LOWER(v.companyName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "v.taxNumber LIKE CONCAT('%', :query, '%')")
    List<VendorEntity> searchVendors(@Param("query") String query);

}

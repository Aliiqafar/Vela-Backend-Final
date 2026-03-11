package com.example.velabackend.repository;

import com.example.velabackend.entity.ProductEntity;
import com.example.velabackend.entity.StoreEntity;
import com.example.velabackend.enums.ProductCategory;
import com.example.velabackend.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    List<ProductEntity> findAllByStoreId(Long storeId);

    //to check uniqueness
    Optional<ProductEntity> findBySku(String sku);

    // To open by slug, not by id
    Optional<ProductEntity> findBySlug(String slug);

    Page<ProductEntity> findAllByStatus(ProductStatus status, Pageable pageable);

    Page<ProductEntity> findAllByStoreIdAndStatus(Long storeId, ProductStatus status, Pageable pageable);

    List<ProductEntity> findAllByCategoryAndStatus(ProductCategory category, ProductStatus status);

    List<ProductEntity> findAllByNameContainingIgnoreCaseAndStatus(String name, ProductStatus status);

}

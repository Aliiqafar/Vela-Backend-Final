package com.example.velabackend.repository;

import com.example.velabackend.entity.CustomerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByUserId(Long userId);

    Optional<CustomerEntity> findByUsername(String username);

    boolean existsByPhoneNumber(String phoneNumber);

    @Query("SELECT c FROM CustomerEntity c WHERE c.user.email = :email")
    Optional<CustomerEntity> findByUserEmail(@Param("email") String email);

    Page<CustomerEntity> findAllByShippingAddressContainingIgnoreCase(String address, Pageable pageable);

    boolean existsByUserId(Long userId);

}

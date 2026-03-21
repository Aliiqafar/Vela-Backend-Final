package com.example.velabackend.service;

import com.example.velabackend.dto.request.RentalRequest;
import com.example.velabackend.dto.response.RentalResponse;
import com.example.velabackend.entity.ProductEntity;
import com.example.velabackend.entity.RentalEntity;
import com.example.velabackend.entity.UserEntity;
import com.example.velabackend.enums.RentalStatus;
//import com.example.velabackend.enums.Role;
import com.example.velabackend.enums.UserRole;
import com.example.velabackend.exception.AlreadyExistsException;
import com.example.velabackend.exception.BadRequestException;
import com.example.velabackend.exception.ResourceNotFoundException;
import com.example.velabackend.mapper.RentalMapper;
import com.example.velabackend.repository.ProductRepository;
import com.example.velabackend.repository.RentalRepository;
import com.example.velabackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final RentalMapper rentalMapper;

    @Transactional
    public RentalResponse createRental(Long customerId, RentalRequest request) {
        log.info("Starting rental creation process for customerId: {} and productId: {}", customerId, request.getProductId());

        UserEntity customer = userRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.error("Rental creation failed: Customer with ID {} not found", customerId);
                    return new ResourceNotFoundException("Customer not found");
                });

        if (customer.getRole() != UserRole.CUSTOMER) {
            log.warn("Access denied: User {} with role {} attempted to rent a product", customerId, customer.getRole());
            throw new BadRequestException("Only users with CUSTOMER role can rent products");
        }

        ProductEntity product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> {
                    log.error("Rental creation failed: Product with ID {} not found", request.getProductId());
                    return new ResourceNotFoundException("Product not found");
                });

        validateDates(request.getStartDate(), request.getEndDate());

        if (rentalRepository.existsOverlappingRental(product.getId(), request.getStartDate(), request.getEndDate())) {
            log.warn("Conflict detected: Product {} is already booked for the requested period: {} - {}",
                    product.getId(), request.getStartDate(), request.getEndDate());
            throw new AlreadyExistsException("Product is already booked for the selected dates");
        }

        BigDecimal totalAmount = calculatePrice(product.getDailyPrice(), request.getStartDate(), request.getEndDate());
        log.info("Price calculated: {} for {} days", totalAmount, Duration.between(request.getStartDate(), request.getEndDate()).toDays());

        RentalEntity rentalEntity = RentalEntity.builder()
                .customer(customer)
                .product(product)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalAmount(totalAmount)
                .status(RentalStatus.PENDING)
                .reminderSent(false)
                .build();

        RentalEntity savedRental = rentalRepository.save(rentalEntity);
        log.info("Rental successfully created with ID: {} for customer: {}", savedRental.getId(), customerId);

        return rentalMapper.toResponse(savedRental);
    }

    public List<RentalResponse> getRentalsByProduct(Long productId) {
        log.info("Fetching all rentals for product ID: {}", productId);
        return rentalRepository.findAllByProductId(productId).stream()
                .map(rentalMapper::toResponse)
                .collect(Collectors.toList());
    }

    public boolean isProductInActiveRental(Long productId) {
        log.info("Checking active/pending rental status for product ID: {}", productId);
        boolean exists = rentalRepository.existsByProductIdAndStatusIn(productId, List.of(RentalStatus.ACTIVE, RentalStatus.PENDING));
        log.debug("Active rental status for product {}: {}", productId, exists);
        return exists;
    }

    public List<RentalResponse> getRentalsByCustomer(Long customerId) {
        log.info("Fetching rental history for customer ID: {}", customerId);
        return rentalRepository.findAllByCustomerId(customerId).stream()
                .map(rentalMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<RentalResponse> getRentalsByStore(Long storeId) {
        log.info("Fetching all rentals for store ID: {}", storeId);
        return rentalRepository.findAllByProductStoreId(storeId).stream()
                .map(rentalMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public RentalResponse updateRentalStatus(Long rentalId, RentalStatus newStatus) {
        log.info("Updating status for rental ID: {} to {}", rentalId, newStatus);

        RentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> {
                    log.error("Update failed: Rental ID {} not found", rentalId);
                    return new ResourceNotFoundException("Rental not found");
                });

        RentalStatus oldStatus = rental.getStatus();
        rental.setStatus(newStatus);
        RentalEntity updatedRental = rentalRepository.save(rental);

        log.info("Rental ID {} status successfully changed from {} to {}", rentalId, oldStatus, newStatus);
        return rentalMapper.toResponse(updatedRental);
    }

    private void validateDates(LocalDateTime start, LocalDateTime end) {
        if (end.isBefore(start) || end.isEqual(start)) {
            log.warn("Invalid date range submitted: Start: {}, End: {}", start, end);
            throw new BadRequestException("End date must be after start date");
        }
    }

    private BigDecimal calculatePrice(BigDecimal dailyPrice, LocalDateTime start, LocalDateTime end) {
        long days = Duration.between(start, end).toDays();
        if (days <= 0) days = 1;
        return dailyPrice.multiply(BigDecimal.valueOf(days));
    }
}
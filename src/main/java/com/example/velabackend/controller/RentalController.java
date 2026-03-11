package com.example.velabackend.controller;

import com.example.velabackend.dto.request.RentalRequest;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.RentalResponse;
import com.example.velabackend.enums.RentalStatus;
import com.example.velabackend.service.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @PostMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<RentalResponse>> createRental(
            @PathVariable Long customerId,
            @Valid @RequestBody RentalRequest request) {

        RentalResponse response = rentalService.createRental(customerId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Rental created successfully."));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getRentalsByCustomer(@PathVariable Long customerId) {
        List<RentalResponse> responses = rentalService.getRentalsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(responses, "Customer rentals retrieved successfully."));
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getRentalsByStore(@PathVariable Long storeId) {
        List<RentalResponse> responses = rentalService.getRentalsByStore(storeId);
        return ResponseEntity.ok(ApiResponse.success(responses, "Store rentals retrieved successfully."));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getRentalsByProduct(@PathVariable Long productId) {
        List<RentalResponse> responses = rentalService.getRentalsByProduct(productId);
        return ResponseEntity.ok(ApiResponse.success(responses, "Product rental history retrieved successfully."));
    }

    @PatchMapping("/{rentalId}/status")
    public ResponseEntity<ApiResponse<RentalResponse>> updateStatus(
            @PathVariable Long rentalId,
            @RequestParam RentalStatus status) {

        RentalResponse response = rentalService.updateRentalStatus(rentalId, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Rental status updated successfully."));
    }

    @GetMapping("/product/{productId}/is-active")
    public ResponseEntity<ApiResponse<Boolean>> checkProductActive(@PathVariable Long productId) {
        boolean isActive = rentalService.isProductInActiveRental(productId);
        return ResponseEntity.ok(ApiResponse.success(isActive, "Product active status checked successfully."));
    }
}
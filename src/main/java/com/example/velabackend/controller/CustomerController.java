package com.example.velabackend.controller;

import com.example.velabackend.dto.request.CustomerRequest;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.CustomerResponse;
import com.example.velabackend.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/create/{userId}")
    public ResponseEntity<ApiResponse<CustomerResponse>> createProfile(
            @PathVariable Long userId,
            @Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.createProfile(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Customer profile created successfully."));
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getProfile(@PathVariable Long userId) {
        CustomerResponse response = customerService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Customer profile retrieved."));
    }

    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getDashboardStats(@PathVariable Long userId) {
        CustomerResponse response = customerService.getDashboardStats(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard stats retrieved."));
    }

    @PutMapping("/update/{userId}")
    public ResponseEntity<ApiResponse<CustomerResponse>> updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully."));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> deactivateProfile(@PathVariable Long userId) {
        customerService.deactivateProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Profile deactivated successfully."));
    }
}
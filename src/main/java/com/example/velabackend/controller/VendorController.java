package com.example.velabackend.controller;

import com.example.velabackend.dto.request.VendorRequest;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.VendorResponse;
import com.example.velabackend.enums.VendorStatus;
import com.example.velabackend.service.VendorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    @PostMapping("/apply/{userId}")
    public ResponseEntity<ApiResponse<VendorResponse>> applyForVendor(
            @PathVariable Long userId,
            @Valid @RequestBody VendorRequest request) {
        VendorResponse response = vendorService.applyForVendor(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Vendor application created successfully."));
    }

    @GetMapping("/my-profile/{userId}")
    public ResponseEntity<ApiResponse<VendorResponse>> getMyProfile(@PathVariable Long userId) {
        VendorResponse response = vendorService.getVendorProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Vendor profile retrieved successfully."));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VendorResponse>>> getAllVendors(
            @RequestParam(required = false) VendorStatus status) {
        List<VendorResponse> response = vendorService.getAllVendors(status);
        return ResponseEntity.ok(ApiResponse.success(response, "Vendors list retrieved successfully."));
    }

    @PatchMapping("/{vendorId}/status")
    public ResponseEntity<ApiResponse<VendorResponse>> updateStatus(
            @PathVariable Long vendorId,
            @RequestParam VendorStatus status) {
        VendorResponse response = vendorService.updateStatus(vendorId, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Vendor status updated successfully."));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<VendorResponse>>> searchVendors(@RequestParam String query) {
        List<VendorResponse> response = vendorService.searchVendors(query);
        return ResponseEntity.ok(ApiResponse.success(response, "Vendor search results retrieved successfully."));
    }
}
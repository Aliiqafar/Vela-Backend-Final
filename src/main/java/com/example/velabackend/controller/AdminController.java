package com.example.velabackend.controller;

import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.VendorResponse;
import com.example.velabackend.enums.VendorStatus;
import com.example.velabackend.service.VendorService;
import com.example.velabackend.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final VendorService vendorService;
    private final CustomerService customerService;

    @GetMapping("/vendors")
    public ResponseEntity<ApiResponse<List<VendorResponse>>> getAllVendors(
            @RequestParam(required = false) VendorStatus status) {
        List<VendorResponse> response = vendorService.getAllVendors(status);
        return ResponseEntity.ok(ApiResponse.success(response, "Admin: Vendors list retrieved."));
    }

    @PatchMapping("/vendors/{vendorId}/status")
    public ResponseEntity<ApiResponse<VendorResponse>> approveOrRejectVendor(
            @PathVariable Long vendorId,
            @RequestParam VendorStatus status) {
        VendorResponse response = vendorService.updateStatus(vendorId, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Admin: Vendor status updated."));
    }

    @DeleteMapping("/customers/{userId}")
    public ResponseEntity<ApiResponse<Void>> banCustomer(@PathVariable Long userId) {
        customerService.deactivateProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Admin: Customer profile deactivated."));
    }
}
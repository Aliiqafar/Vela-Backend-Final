package com.example.velabackend.controller;

import com.example.velabackend.dto.request.StoreRequest;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.StoreResponse;
import com.example.velabackend.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
@Validated
public class StoreController {

    private final StoreService storeService;

    @PostMapping("/apply/{userId}")
    public ResponseEntity<ApiResponse<StoreResponse>> createStore(
            @Valid @RequestBody StoreRequest request,
            @PathVariable Long userId) {
        StoreResponse data = storeService.createStore(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(data, "Store created successfully for vendor."));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StoreResponse>> fullUpdate(
            @PathVariable Long id,
            @Valid @RequestBody StoreRequest request) {
        StoreResponse data = storeService.fullUpdateStore(id, request);
        return ResponseEntity.ok(ApiResponse.success(data, "Store fully updated."));
    }

    @PatchMapping("/{id}/name")
    public ResponseEntity<ApiResponse<Void>> updateName(@PathVariable Long id, @RequestParam String name) {
        storeService.storeNameUpdate(id, name);
        return ResponseEntity.ok(ApiResponse.success(null, "Store name updated successfully."));
    }

    @PatchMapping("/{id}/email")
    public ResponseEntity<ApiResponse<Void>> updateEmail(@PathVariable Long id, @RequestParam String email) {
        storeService.storeEmailUpdate(id, email);
        return ResponseEntity.ok(ApiResponse.success(null, "Store email updated successfully."));
    }

    @PatchMapping("/{id}/address")
    public ResponseEntity<ApiResponse<Void>> updateAddress(@PathVariable Long id, @RequestParam String address) {
        storeService.storeUpdateAddress(id, address);
        return ResponseEntity.ok(ApiResponse.success(null, "Store address updated successfully."));
    }

    @PatchMapping("/{id}/phone")
    public ResponseEntity<ApiResponse<Void>> updatePhone(@PathVariable Long id, @RequestParam String phoneNumber) {
        storeService.storePhoneUpdate(id, phoneNumber);
        return ResponseEntity.ok(ApiResponse.success(null, "Store phone updated successfully."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStore(@PathVariable Long id) {
        storeService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Store deactivated successfully."));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StoreResponse>> getById(@PathVariable Long id) {
        StoreResponse data = storeService.getStoreById(id);
        return ResponseEntity.ok(ApiResponse.success(data, "Store retrieved successfully."));
    }

    @GetMapping("/search/name")
    public ResponseEntity<ApiResponse<StoreResponse>> getByName(@RequestParam String name) {
        StoreResponse data = storeService.getStoreByName(name);
        return ResponseEntity.ok(ApiResponse.success(data, "Store found by name."));
    }

    @GetMapping("/search/phone")
    public ResponseEntity<ApiResponse<StoreResponse>> getByPhone(@RequestParam String phone) {
        StoreResponse data = storeService.getStoreByPhoneNumber(phone);
        return ResponseEntity.ok(ApiResponse.success(data, "Store found by phone number."));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<StoreResponse>> getByUserId(@PathVariable Long userId) {
        StoreResponse data = storeService.getStoreByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(data, "Store retrieved for the given user."));
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<ApiResponse<List<StoreResponse>>> getByVendorId(@PathVariable Long vendorId) {
        List<StoreResponse> data = storeService.getStoresByVendorId(vendorId);
        return ResponseEntity.ok(ApiResponse.success(data, "Stores retrieved for the given vendor."));
    }


    @GetMapping("/active/list")
    public ResponseEntity<ApiResponse<List<StoreResponse>>> getAllActiveList() {
        List<StoreResponse> data = storeService.getAllActiveStoresList();
        return ResponseEntity.ok(ApiResponse.success(data, "All active stores list retrieved."));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<StoreResponse>>> getAllActiveStores(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sort[0]).descending());
        Page<StoreResponse> data = storeService.getAllActiveStores(pageable);
        return ResponseEntity.ok(ApiResponse.success(data, "Active stores page retrieved."));
    }
}
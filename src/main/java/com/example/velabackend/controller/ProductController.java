package com.example.velabackend.controller;

import com.example.velabackend.dto.request.ProductRequest;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.ProductResponse;
import com.example.velabackend.enums.ProductCategory;
import com.example.velabackend.enums.ProductStatus;
import com.example.velabackend.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping(value = "/{storeId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @PathVariable Long storeId,
            @RequestPart("product") @Valid ProductRequest request,
            @RequestPart(value = "images", required = false) MultipartFile[] images) {

        ProductResponse data = productService.createProduct(storeId, request, images);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(data, "Product created successfully"));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(Pageable pageable) {
        Page<ProductResponse> data = productService.getAllActiveProducts(pageable);
        return ResponseEntity.ok(ApiResponse.success(data, "All active products retrieved"));
    }

    @GetMapping("/store/{storeId}")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProductsByStore(@PathVariable Long storeId,
                                                                                 Pageable pageable) {
        Page<ProductResponse> data = productService.getActiveProductsByStore(storeId, pageable);
        return ResponseEntity.ok(ApiResponse.success(data, "Store products retrieved successfully"));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySlug(@PathVariable String slug) {
        ProductResponse data = productService.getProductBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(data, "Product details retrieved"));
    }

    @PatchMapping("/{id}/name")
    public ResponseEntity<ApiResponse<ProductResponse>> updateName(@PathVariable Long id,
                                                                   @RequestParam @NotBlank(message = "Name cannot be blank") String name) {
        ProductResponse data = productService.updateName(id, name);
        return ResponseEntity.ok(ApiResponse.success(data, "Product name updated successfully"));
    }

    @PatchMapping("/{id}/price")
    public ResponseEntity<ApiResponse<ProductResponse>> updatePrice(@PathVariable Long id,
                                                                    @RequestParam @DecimalMin(value = "0.0", inclusive = false) BigDecimal price) {
        ProductResponse data = productService.updatePrice(id, price);
        return ResponseEntity.ok(ApiResponse.success(data, "Product price updated successfully"));
    }

    @PatchMapping("/{id}/daily-price")
    public ResponseEntity<ApiResponse<ProductResponse>> updateDailyPrice(@PathVariable Long id,
                                                                         @RequestParam @DecimalMin(value = "0.0", inclusive = false) BigDecimal dailyPrice) {
        ProductResponse data = productService.updateDailyPrice(id, dailyPrice);
        return ResponseEntity.ok(ApiResponse.success(data, "Product daily rental price updated successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> searchProducts(@RequestParam String name) {
        List<ProductResponse> data = productService.searchProducts(name);
        return ResponseEntity.ok(ApiResponse.success(data, "Search results for: " + name));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(@PathVariable ProductCategory category) {
        List<ProductResponse> data = productService.getProductsByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(data, "Products retrieved for category: " + category));
    }

    @GetMapping("/store/{storeId}/all-inventory")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllStoreInventory(@PathVariable Long storeId) {
        List<ProductResponse> data = productService.getAllProductsByStore(storeId);
        return ResponseEntity.ok(ApiResponse.success(data, "Full store inventory retrieved"));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStock(@PathVariable Long id,
                                                                    @RequestParam @Min(0) Integer stock) {
        ProductResponse data = productService.updateStock(id, stock);
        return ResponseEntity.ok(ApiResponse.success(data, "Product stock updated successfully"));
    }

    @PatchMapping("/{id}/category")
    public ResponseEntity<ApiResponse<ProductResponse>> updateCategory(@PathVariable Long id,
                                                                       @RequestParam @NotNull ProductCategory category) {
        ProductResponse data = productService.updateCategory(id, category);
        return ResponseEntity.ok(ApiResponse.success(data, "Product category updated successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStatus(@PathVariable Long id,
                                                                     @RequestParam @NotNull ProductStatus status) {
        ProductResponse data = productService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(data, "Product status updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.softDeleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Product deleted successfully"));
    }
}
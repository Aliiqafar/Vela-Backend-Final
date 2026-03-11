package com.example.velabackend.dto.response;

import com.example.velabackend.enums.ProductCategory;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal dailyPrice;
    private String sku;
    private String slug;
    private String imageUrl;
    private ProductCategory category;
    private Integer stockQuantity;
    private Long storeId;
    private String storeName;
    private LocalDateTime createdAt;
}

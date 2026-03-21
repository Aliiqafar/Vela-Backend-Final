package com.example.velabackend.entity;

import com.example.velabackend.enums.ProductCategory;
import com.example.velabackend.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    @Column(nullable = false)
    private BigDecimal dailyPrice;

    @Column(nullable = false, unique = true)
    private String sku;


    //url ucun
    @Column(nullable = false, unique = true)
    private String slug;

    private List<String> imageUrls = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private ProductCategory category;

    private Integer stockQuantity;

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.DRAFT;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private StoreEntity store;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FavoriteEntity> favoritedBy = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<RentalEntity> rentals;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

}

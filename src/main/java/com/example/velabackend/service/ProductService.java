package com.example.velabackend.service;

import com.example.velabackend.dto.request.ProductRequest;
import com.example.velabackend.dto.response.ProductResponse;
import com.example.velabackend.entity.ProductEntity;
import com.example.velabackend.entity.StoreEntity;
import com.example.velabackend.enums.ProductCategory;
import com.example.velabackend.enums.ProductStatus;
import com.example.velabackend.exception.AlreadyExistsException;
import com.example.velabackend.exception.BadRequestException;
import com.example.velabackend.exception.ResourceNotFoundException;
import com.example.velabackend.mapper.ProductMapper;
import com.example.velabackend.repository.ProductRepository;
import com.example.velabackend.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final StoreRepository storeRepository;
    private final CloudinaryService cloudinaryService;

    @Transactional
    public ProductResponse createProduct(Long storeId, ProductRequest productRequest, MultipartFile[] images) {
        log.info("Initiating product creation for storeId: {}", storeId);

        // Store yoxlanışı
        StoreEntity storeEntity = storeRepository.findById(storeId)
                .orElseThrow(() -> {
                    log.error("Store lookup failed: Store with id {} not found", storeId);
                    return new ResourceNotFoundException("Store not found with id: " + storeId);
                });

        // Şəkilləri Cloudinary-ə yüklə (bir sorguda bütün şəkillər)
        List<String> imageUrls = null;
        if (images != null && images.length > 0) {
            imageUrls = cloudinaryService.uploadMultipleFiles(images);
            log.info("Images uploaded to Cloudinary: {} images", imageUrls.size());
        }

        // Product entity-ni yarat
        ProductEntity productEntity = productMapper.toEntity(productRequest);

        // SKU və slug generasiya
        String trimmedName = productRequest.getName().trim();
        String finalSku = handleSku(productRequest.getSku() != null ? productRequest.getSku().trim() : null);

        productEntity.setName(trimmedName);
        productEntity.setSku(finalSku);
        productEntity.setSlug(generateSlug(trimmedName));
        productEntity.setStore(storeEntity);
        productEntity.setStatus(ProductStatus.ACTIVE);
        productEntity.setImageUrls(imageUrls);  // Bütün şəkil URL-lərini yadda saxla

        // Product-ı database-ə yadda saxla
        ProductEntity savedProduct = productRepository.save(productEntity);

        log.info("Product successfully created. ID: {}, SKU: {}, Images count: {}",
                savedProduct.getId(), finalSku,
                imageUrls != null ? imageUrls.size() : 0);

        return productMapper.toResponse(savedProduct);
    }

    public Page<ProductResponse> getAllActiveProducts(Pageable pageable) {
        log.info("Fetching all active products with pagination: {}", pageable);
        return productRepository.findAllByStatus(ProductStatus.ACTIVE, pageable)
                .map(productMapper::toResponse);
    }

    public Page<ProductResponse> getActiveProductsByStore(Long storeId, Pageable pageable) {
        log.info("Fetching active products for storeId: {} with pagination", storeId);
        return productRepository.findAllByStoreIdAndStatus(storeId, ProductStatus.ACTIVE, pageable)
                .map(productMapper::toResponse);
    }

    public ProductResponse getProductBySlug(String slug) {
        log.info("Fetching product details for slug: {}", slug);
        return productRepository.findBySlug(slug)
                .map(productMapper::toResponse)
                .orElseThrow(() -> {
                    log.error("Product not found with slug: {}", slug);
                    return new ResourceNotFoundException("Product not found with slug: " + slug);
                });
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String name) {
        log.info("Searching products by name: {}", name);
        return productRepository.findAllByNameContainingIgnoreCaseAndStatus(name, ProductStatus.ACTIVE)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(ProductCategory category) {
        log.info("Fetching products in category: {}", category);
        return productRepository.findAllByCategoryAndStatus(category, ProductStatus.ACTIVE)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProductsByStore(Long storeId) {
        log.info("Fetching all products for store ID: {}", storeId);

        if (!storeRepository.existsById(storeId)) {
            log.error("Fetch products failed: Store not found with ID: {}", storeId);
            throw new ResourceNotFoundException("Store not found with ID: " + storeId);
        }

        return productRepository.findAllByStoreId(storeId)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Transactional
    public ProductResponse updateName(Long id, String newName) {
        log.info("Updating name for product ID: {} to '{}'", id, newName);
        ProductEntity product = findByIdOrThrow(id);
        product.setName(newName.trim());
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updatePrice(Long id, BigDecimal newPrice) {
        log.info("Updating price for product ID: {} to {}", id, newPrice);
        ProductEntity product = findByIdOrThrow(id);

        if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Attempted to set invalid price: {} for product ID: {}", newPrice, id);
            throw new BadRequestException("Price must be greater than zero");
        }

        product.setPrice(newPrice);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateDailyPrice(Long id, BigDecimal newDailyPrice) {
        log.info("Updating daily rental price for product ID: {} to {}", id, newDailyPrice);
        ProductEntity product = findByIdOrThrow(id);

        if (newDailyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Attempted to set invalid daily price: {} for product ID: {}", newDailyPrice, id);
            throw new BadRequestException("Daily rental price must be greater than zero");
        }

        product.setDailyPrice(newDailyPrice);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateStock(Long id, Integer newStock) {
        log.info("Updating stock quantity for product ID: {} to {}", id, newStock);
        ProductEntity product = findByIdOrThrow(id);

        if (newStock < 0) {
            log.warn("Attempted to set negative stock: {} for product ID: {}", newStock, id);
            throw new BadRequestException("Stock cannot be negative");
        }

        product.setStockQuantity(newStock);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateCategory(Long id, ProductCategory newCategory) {
        log.info("Updating category for product ID: {} to {}", id, newCategory);
        ProductEntity product = findByIdOrThrow(id);
        product.setCategory(newCategory);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateStatus(Long id, ProductStatus newStatus) {
        log.info("Changing status for product ID: {} to {}", id, newStatus);
        ProductEntity product = findByIdOrThrow(id);

        if (product.getStatus() == ProductStatus.DELETED) {
            log.error("Refused to update status for DELETED product ID: {}", id);
            throw new BadRequestException("Cannot modify a deleted product");
        }

        product.setStatus(newStatus);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void softDeleteProduct(Long id) {
        log.info("Soft deleting product with ID: {}", id);
        ProductEntity product = findByIdOrThrow(id);
        product.setStatus(ProductStatus.DELETED);
        productRepository.save(product);
        log.info("Product ID: {} status set to DELETED", id);
    }

    private ProductEntity findByIdOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product lookup failed: ID {} not found", id);
                    return new ResourceNotFoundException("Product not found with id: " + id);
                });
    }

    private String handleSku(String sku) {
        if (sku == null || sku.isBlank()) {
            String autoSku = "VLA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.debug("No SKU provided. Generated auto-SKU: {}", autoSku);
            return autoSku;
        }
        if (productRepository.findBySku(sku).isPresent()) {
            log.warn("Duplicate SKU detected: {}", sku);
            throw new AlreadyExistsException("SKU already exists!");
        }
        return sku;
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .trim()
                .replace(" ", "-")
                .replaceAll("[^a-z0-9-]", "")
                .concat("-" + UUID.randomUUID().toString().substring(0, 5));
    }
}
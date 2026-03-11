package com.example.velabackend.service;

import com.example.velabackend.dto.request.FavoriteRequest;
import com.example.velabackend.dto.response.FavoriteResponse;
import com.example.velabackend.entity.FavoriteEntity;
import com.example.velabackend.entity.ProductEntity;
import com.example.velabackend.entity.UserEntity;
import com.example.velabackend.exception.ResourceNotFoundException; // Əlavə olundu
import com.example.velabackend.mapper.FavoriteMapper;
import com.example.velabackend.repository.FavoriteRepository;
import com.example.velabackend.repository.ProductRepository;
import com.example.velabackend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final FavoriteMapper favoriteMapper;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional
    public void toggleFavorite(FavoriteRequest request) {
        log.info("Attempting to toggle favorite for user ID: {} and product ID: {}",
                request.getUserId(), request.getProductId());

        UserEntity user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.error("Favorite toggle failed: User not found with ID: {}", request.getUserId());
                    return new ResourceNotFoundException("User not found with ID: " + request.getUserId());
                });

        ProductEntity product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> {
                    log.error("Favorite toggle failed: Product not found with ID: {}", request.getProductId());
                    return new ResourceNotFoundException("Product not found with ID: " + request.getProductId());
                });

        Optional<FavoriteEntity> existing = favoriteRepository
                .findByUserIdAndProductId(request.getUserId(), request.getProductId());

        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            log.info("Product successfully removed from favorites for user ID: {}", request.getUserId());
        } else {
            FavoriteEntity favorite = FavoriteEntity.builder()
                    .user(user)
                    .product(product)
                    .build();

            favoriteRepository.save(favorite);
            log.info("Product successfully added to favorites for user ID: {}", request.getUserId());
        }
    }

    public List<FavoriteResponse> getFavoritesByUserId(Long userId) {
        log.info("Fetching all favorite products for user ID: {}", userId);

        if (!userRepository.existsById(userId)) {
            log.warn("Fetch favorites failed: User not found with ID: {}", userId);
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        List<FavoriteEntity> favorites = favoriteRepository.findAllByUserId(userId);
        log.info("Successfully retrieved {} favorite items for user ID: {}", favorites.size(), userId);
        return favoriteMapper.toResponseList(favorites);
    }

    @Transactional
    public void deleteFavoriteExplicitly(Long userId, Long productId) {
        log.info("Executing explicit delete for user: {} and product: {}", userId, productId);

        favoriteRepository.deleteByUserIdAndProductId(userId, productId);

        log.info("Favorite deleted successfully.");
    }

    public boolean isProductFavorite(Long userId, Long productId) {
        log.debug("Checking favorite status for user ID: {} and product ID: {}", userId, productId);
        return favoriteRepository.existsByUserIdAndProductId(userId, productId);
    }
}
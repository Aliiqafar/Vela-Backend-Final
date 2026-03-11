package com.example.velabackend.controller;

import com.example.velabackend.dto.request.FavoriteRequest;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.FavoriteResponse;
import com.example.velabackend.service.FavoriteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteService favoriteService;

    @PostMapping("/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleFavorite(@Valid @RequestBody FavoriteRequest request) {
        favoriteService.toggleFavorite(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Operation successful", null, LocalDateTime.now()));
    }

    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<Void>> removeFavoriteExplicitly(
            @RequestParam Long userId,
            @RequestParam Long productId) {

        favoriteService.deleteFavoriteExplicitly(userId, productId);

        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Product removed from favorites successfully",
                null,
                LocalDateTime.now()
        ));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<FavoriteResponse>>> getFavorites(@PathVariable Long userId) {
        List<FavoriteResponse> data = favoriteService.getFavoritesByUserId(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Favorites retrieved successfully", data, LocalDateTime.now()));
    }

    @GetMapping("/check")
    public ResponseEntity<ApiResponse<Boolean>> checkFavoriteStatus(
            @RequestParam Long userId,
            @RequestParam Long productId) {
        boolean isFavorite = favoriteService.isProductFavorite(userId, productId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Favorite status retrieved", isFavorite, LocalDateTime.now()));
    }

}

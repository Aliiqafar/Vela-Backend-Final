package com.example.velabackend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FavoriteResponse {
    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private Double productPrice;
    private List<String> productImage;
    private LocalDateTime createdAt;
}

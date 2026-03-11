package com.example.velabackend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class FavoriteRequest {

    @NotNull(message = "User ID cannot be blank.")
    private Long userId;

    @NotNull(message = "Product ID cannot be blank.")
    private Long productId;

}

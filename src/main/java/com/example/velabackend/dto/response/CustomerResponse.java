package com.example.velabackend.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerResponse {
    private Long id;
    private String username;
    private String phoneNumber;
    private String shippingAddress;

    private int totalRentals;
    private int totalFavorites;

    private Long userId;
    private String email;
    private LocalDateTime createdAt;
}

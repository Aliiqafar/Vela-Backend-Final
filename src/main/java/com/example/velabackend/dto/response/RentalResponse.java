package com.example.velabackend.dto.response;

import com.example.velabackend.enums.RentalStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RentalResponse {
    private Long id;
    private Long productId;
    private String productName;
    private Long customerId;
    private String customerFullName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private BigDecimal totalAmount;
    private RentalStatus status;
    private LocalDateTime createdAt;
}

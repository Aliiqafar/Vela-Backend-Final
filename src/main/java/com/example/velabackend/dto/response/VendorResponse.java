package com.example.velabackend.dto.response;

import com.example.velabackend.enums.VendorStatus;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class VendorResponse {
    private Long id;
    private String companyName;
    private String taxNumber;
    private String description;
    private VendorStatus status;
    private LocalDateTime createdAt;
    private Long userId;
    private String userEmail;
}

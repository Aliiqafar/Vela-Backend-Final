package com.example.velabackend.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StoreResponse {
    private Long id;
    private String name;
    private String address;
    private String email;
    private String phoneNumber;
    private Boolean active;
    private Long vendorId;
    private String vendorName;
}

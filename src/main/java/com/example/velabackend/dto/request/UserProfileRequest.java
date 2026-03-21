package com.example.velabackend.dto.request;

import com.example.velabackend.enums.RegistrationStatus;
import com.example.velabackend.enums.UserRole;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileRequest implements Serializable {

    private Integer id;
    private String username;
    private String email;

    private String token;
    private String refreshToken;
    private RegistrationStatus registrationStatus;
    private Boolean isVerified;
    private UserRole role;
}

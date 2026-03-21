package com.example.velabackend.mapper;

import com.example.velabackend.dto.request.RegistrationCustomerRequest;
import com.example.velabackend.dto.request.RegistrationVendorRequest;
import com.example.velabackend.dto.request.UserProfileRequest;
import com.example.velabackend.dto.request.UserRequest;
import com.example.velabackend.dto.response.RegistrationResponse;
import com.example.velabackend.dto.response.UserResponse;
import com.example.velabackend.entity.UserEntity;
import com.example.velabackend.enums.RegistrationStatus;
import com.example.velabackend.enums.UserRole;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class UserMapper {

    // UserRequest -> UserEntity
    public UserEntity toEntity(UserRequest userRequest) {
        if (userRequest == null) {
            return null;
        }

        UserEntity user = new UserEntity();
        user.setUsername(userRequest.getUsername());
        user.setPassword(userRequest.getPassword());
        user.setEmail(userRequest.getEmail());
        user.setRole(userRequest.getRole());
        user.setActive(true);
        user.setRegistrationStatus(RegistrationStatus.ACTIVE);

        return user;
    }

    // UserEntity -> UserResponse
    public UserResponse toResponse(UserEntity userEntity) {
        if (userEntity == null) {
            return null;
        }

        UserResponse response = new UserResponse();
        response.setId(userEntity.getId());
        response.setUsername(userEntity.getUsername());
        response.setEmail(userEntity.getEmail());
        response.setRole(userEntity.getRole());
//        response.setRegistrationStatus(userEntity.getRegistrationStatus());
//        response.setActive(userEntity.getActive());

        return response;
    }

    // UserEntity + token + refreshToken -> UserProfileRequest
    public UserProfileRequest userToUserProfileDTO(UserEntity user, String token, String refreshToken) {
        if (user == null) {
            return null;
        }

        UserProfileRequest dto = new UserProfileRequest();
        dto.setId(user.getId() != null ? user.getId().intValue() : null);
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setToken(token);
        dto.setRefreshToken(refreshToken);
        dto.setRegistrationStatus(user.getRegistrationStatus());
        dto.setIsVerified(user.getActive());
        dto.setRole(user.getRole());

        return dto;
    }

    // RegistrationVendorRequest -> UserEntity
    public UserEntity fromDtoVendor(RegistrationVendorRequest request) {
        if (request == null) {
            return null;
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getStoreName());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setRole(UserRole.VENDOR);
        user.setActive(false);
        user.setRegistrationStatus(RegistrationStatus.INACTIVE);

        return user;
    }

    // RegistrationCustomerRequest -> UserEntity
    public UserEntity fromDtoBuyer(RegistrationCustomerRequest request) {
        if (request == null) {
            return null;
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.getBusinessName());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setRole(UserRole.CUSTOMER);
        user.setActive(false);
        user.setRegistrationStatus(RegistrationStatus.INACTIVE);

        return user;
    }

    // UserEntity -> RegistrationResponse
    public RegistrationResponse userToRegistrationResponseDTO(UserEntity user) {
        if (user == null) {
            return null;
        }

        RegistrationResponse response = new RegistrationResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setRegistrationStatus(user.getRegistrationStatus());

        return response;
    }

    // Əgər roles set-i varsa (əgər UserEntity-də roles Set<UserRole> varsa)
    protected UserRole mapRoles(Set<UserRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return null;
        }
        // İlk rolü qaytarır
        return roles.iterator().next();
    }
}
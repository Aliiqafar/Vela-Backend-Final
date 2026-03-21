package com.example.velabackend.service;

import com.example.velabackend.dto.request.*;
import com.example.velabackend.dto.response.ApiResponse;
import com.example.velabackend.dto.response.RegistrationResponse;
import com.example.velabackend.entity.RefreshToken;
import com.example.velabackend.entity.UserEntity;
import com.example.velabackend.enums.RegistrationStatus;
import com.example.velabackend.enums.UserRole;
import com.example.velabackend.exception.DataExistException;
import com.example.velabackend.exception.InvalidDataException;
import com.example.velabackend.exception.InvalidPasswordException;
import com.example.velabackend.exception.NotFoundException;
import com.example.velabackend.mapper.UserMapper;
//import com.example.velabackend.repository.RoleRepository;
import com.example.velabackend.repository.UserRepository;
import com.example.velabackend.security.validator.AccessValidator;
import com.example.velabackend.util.ApiUtils;
import com.example.velabackend.util.JwtUtils;
import com.example.velabackend.util.PasswordUtils;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
//    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessValidator accessValidator;
    private final ApiUtils apiUtil;
//    private final EmailVerificationService emailVerificationService;


    public ApiResponse<UserProfileRequest> login(@NotNull LoginRequest request) {
        log.trace("NAME_OF_CURRENT_METHOD");

        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        }catch (BadCredentialsException e){
            throw new InvalidDataException("INVALID_USER_OR_PASSWORD");
        }

        UserEntity user = userRepository.findByEmail(request.getEmail()).
                orElseThrow(() -> new InvalidDataException("INVALID_USER_OR_PASSWORD"));

        RefreshToken refreshToken = refreshTokenService.generateOrUpdateRefreshToken(user);
        String token = jwtUtils.generateToken(user);
        UserProfileRequest userProfileDTO = userMapper.userToUserProfileDTO(user, token, refreshToken.getToken());
        userProfileDTO.setToken(token);

        return ApiResponse.success(userProfileDTO, "success");
    }

    @Transactional
    public ApiResponse<UserProfileRequest> refreshAccessToken(String refreshTokenValue) {
        log.trace("NAME_OF_CURRENT_METHOD");

        RefreshToken refreshToken = refreshTokenService.validateAndRefreshToken(refreshTokenValue);
        UserEntity user = refreshToken.getUser();

//        if (user.getRegistrationStatus() != RegistrationStatus.ACTIVE) {
//            throw new InvalidDataException(ApiErrorMessage.EMAIL_NOT_VERIFIED.getMessage());
//        }

        String accessToken = jwtUtils.generateToken(user);


        return ApiResponse.createSuccessfulWithNewToken(userMapper.userToUserProfileDTO(
                user, accessToken, refreshToken.getToken()));

//        return IamResponse.createSuccessfulWithNewToken(
//                userMapper.userToUserProfileDTO(user, accessToken, refreshToken.getToken())
//        );
    }

    public ApiResponse<RegistrationResponse> registerSeller(@NotNull RegistrationVendorRequest request) {
        log.trace("NAME_OF_CURRENT_METHOD");

        userRepository.findByUsername(request.getStoreName()).ifPresent(existingStoreName -> {
            throw new DataExistException("STORE_NAME_ALREADY_EXISTS");
        });

        accessValidator.validateNewUser(
                request.getEmail(),
                request.getPassword(),
                request.getConfirmPassword()
        );

//        Role sellerRole = roleRepository.findByName(UserRole.VENDOR.getRole())
//                .orElseThrow(() -> new NotFoundException("SELLER_ROLE_NOT_FOUND"));

        UserEntity newUser = userMapper.fromDtoVendor(request);

//        Delete then
        newUser.setRegistrationStatus(RegistrationStatus.ACTIVE);

        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
//        Set<Role> roles = new HashSet<>();
//        roles.add(sellerRole);
        newUser.setRole(UserRole.VENDOR);
        userRepository.save(newUser);


        RegistrationResponse responseDto =
                userMapper.userToRegistrationResponseDTO(newUser);

        return ApiResponse.success(responseDto, "success");

    }

    public ApiResponse<RegistrationResponse> registerBuyer(@NotNull RegistrationCustomerRequest request) {
        log.trace("NAME_OF_CURRENT_METHOD");

        userRepository.findByUsername(request.getBusinessName()).ifPresent(existingBusinessName -> {
            throw new DataExistException("BUSINESS_NAME_ALREADY_EXISTS");
        });

        accessValidator.validateNewUser(
                request.getEmail(),
                request.getPassword(),
                request.getConfirmPassword()
        );

//        Role buyerRole = roleRepository.findByName(UserRole.CUSTOMER.getRole())
//                .orElseThrow(() -> new NotFoundException("BUYER_ROLE_NOT_FOUND"));

        UserEntity newUser = userMapper.fromDtoBuyer(request);

//        Delete then
        newUser.setRegistrationStatus(RegistrationStatus.ACTIVE);

        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
//        Set<Role> roles = new HashSet<>();
//        roles.add(buyerRole);
        newUser.setRole(UserRole.CUSTOMER);
        userRepository.save(newUser);


        RegistrationResponse responseDto =
                userMapper.userToRegistrationResponseDTO(
                        newUser
                );

        return ApiResponse.success(responseDto, "success");
    }

    @Transactional
    public ApiResponse<String> changePassword(ChangePasswordRequest request) {
        log.trace("NAME_OF_CURRENT_METHOD");

        Integer userId = apiUtil.getUserIdFromAuthentication();
        UserEntity user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new NotFoundException("USER_NOT_FOUND_BY_ID"));

        if (PasswordUtils.isNotValidPassword(request.getPassword())) {
            throw new InvalidPasswordException("INVALID_PASSWORD");
        }

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        return ApiResponse.success(request.getPassword(), "PASSWORD_CHANGED_SUCCESSFULLY");
    }
}

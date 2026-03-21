//package com.example.velabackend.mapper;
//
//import com.example.velabackend.dto.request.RegistrationCustomerRequest;
//import com.example.velabackend.dto.request.RegistrationVendorRequest;
//import com.example.velabackend.dto.request.UserProfileRequest;
//import com.example.velabackend.dto.request.UserRequest;
//import com.example.velabackend.dto.response.RegistrationResponse;
//import com.example.velabackend.dto.response.UserResponse;
//import com.example.velabackend.entity.UserEntity;
//import org.mapstruct.Mapper;
//import org.mapstruct.Mapping;
//
////@Mapper(componentModel = "spring" ,uses = StringTrimmer.class)
//public interface UserMapperOld {
//
//    UserEntity toEntity(UserRequest userRequest);
//
//    UserResponse ToResponse(UserEntity userEntity);
//
//    @Mapping(target = "role", expression = "java(mapRoles(user.getRoles()))")
//    @Mapping(target = "username", source = "user.username")
//    @Mapping(target = "email", source = "user.email")
//    @Mapping(target = "token", source = "token")
//    @Mapping(target = "refreshToken", source = "refreshToken")
//    UserProfileRequest userToUserProfileDTO(UserEntity user, String token, String refreshToken);
//
//    //    @Mapping(target = "companyName", ignore = true)
////    @Mapping(target = "address", ignore = true)
//    @Mapping(target = "id", ignore = true)
//    @Mapping(target = "role", ignore = true)
//    @Mapping(target = "password", ignore = true)
////    @Mapping(target = "created", expression = "java(java.time.LocalDateTime.now())")
////    @Mapping(target = "deleted", constant = "false")
//    @Mapping(target = "registrationStatus", expression = "java(RegistrationStatus.INACTIVE)")
//    @Mapping(target = "username", source = "storeName")
//    UserEntity fromDtoVendor(RegistrationVendorRequest request);
//
//    @Mapping(target = "role", expression = "java(mapRoles(user.getRoles()))")
//    @Mapping(target = "username", source = "user.username")
//    @Mapping(target = "email", source = "user.email")
//    RegistrationResponse userToRegistrationResponseDTO(UserEntity user);
//
//    //    @Mapping(target = "companyName", ignore = true)
//    @Mapping(target = "id", ignore = true)
//    @Mapping(target = "role", ignore = true)
//    @Mapping(target = "password", ignore = true)
////    @Mapping(target = "created", expression = "java(java.time.LocalDateTime.now())")
//    @Mapping(target = "active", constant = "false")
//    @Mapping(target = "registrationStatus", expression = "java(RegistrationStatus.INACTIVE)")
////    @Mapping(target = "address", ignore = true)
////    @Mapping(target = "contactInfo", ignore = true)
//    @Mapping(target = "username", source = "businessName")
//    UserEntity fromDtoBuyer(RegistrationCustomerRequest request);
//
//}

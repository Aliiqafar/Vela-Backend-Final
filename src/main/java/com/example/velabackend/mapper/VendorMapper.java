package com.example.velabackend.mapper;

import com.example.velabackend.dto.request.VendorRequest;
import com.example.velabackend.dto.response.VendorResponse;
import com.example.velabackend.entity.UserEntity;
import com.example.velabackend.entity.VendorEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VendorMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", source = "user")
    @Mapping(target = "stores", ignore = true)
    VendorEntity toEntity(VendorRequest request, UserEntity user);


    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    VendorResponse toResponse(VendorEntity entity);
}

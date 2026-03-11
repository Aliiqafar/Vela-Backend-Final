package com.example.velabackend.mapper;

import com.example.velabackend.dto.request.CustomerRequest;
import com.example.velabackend.dto.response.CustomerResponse;
import com.example.velabackend.entity.CustomerEntity;
import com.example.velabackend.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", source = "user")
    CustomerEntity toEntity(CustomerRequest request, UserEntity user);

    CustomerResponse toResponse(CustomerEntity customer);

}

package com.example.velabackend.mapper;

import com.example.velabackend.dto.response.RentalResponse;
import com.example.velabackend.entity.RentalEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RentalMapper {
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "customer.username", target = "customerFullName")
    RentalResponse toResponse(RentalEntity entity);
}
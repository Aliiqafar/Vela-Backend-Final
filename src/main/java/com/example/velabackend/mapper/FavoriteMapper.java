package com.example.velabackend.mapper;

import com.example.velabackend.dto.response.FavoriteResponse;
import com.example.velabackend.entity.FavoriteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface FavoriteMapper {
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productPrice", source = "product.price")
    @Mapping(target = "productImage", source = "product.imageUrls")
    FavoriteResponse toResponse(FavoriteEntity entity);

    List<FavoriteResponse> toResponseList(List<FavoriteEntity> entities);
}

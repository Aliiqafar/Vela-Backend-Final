package com.example.velabackend.mapper;

import com.example.velabackend.dto.request.ProductRequest;
import com.example.velabackend.dto.response.ProductResponse;
import com.example.velabackend.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",uses = StringTrimmer.class)
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "store", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "slug", ignore = true)
    @Mapping(target = "status", ignore = true)
    ProductEntity toEntity(ProductRequest request);

    @Mapping(source = "store.id", target = "storeId")
    @Mapping(source = "store.name", target = "storeName")
    ProductResponse toResponse(ProductEntity entity);
}

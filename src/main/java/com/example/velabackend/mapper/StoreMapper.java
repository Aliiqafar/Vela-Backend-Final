package com.example.velabackend.mapper;

import com.example.velabackend.dto.request.StoreRequest;
import com.example.velabackend.dto.response.StoreResponse;
import com.example.velabackend.entity.StoreEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StoreMapper {

    @Mapping(target = "vendor", ignore = true)
    StoreEntity toStoreEntity(StoreRequest request);

    @Mapping(source = "vendor.id", target = "vendorId")
    @Mapping(source = "vendor.companyName", target = "vendorName")
    StoreResponse toStoreResponse(StoreEntity entity);
}
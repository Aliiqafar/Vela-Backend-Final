package com.example.velabackend.service;

import com.example.velabackend.dto.request.StoreRequest;
import com.example.velabackend.dto.response.StoreResponse;
import com.example.velabackend.entity.StoreEntity;
import com.example.velabackend.entity.VendorEntity;
import com.example.velabackend.exception.AlreadyExistsException;
import com.example.velabackend.exception.BadRequestException;
import com.example.velabackend.exception.ResourceNotFoundException;
import com.example.velabackend.mapper.StoreMapper;
import com.example.velabackend.repository.StoreRepository;
import com.example.velabackend.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StoreService {

    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;
    private final VendorRepository vendorRepository;

    @Transactional
    public StoreResponse createStore(StoreRequest storeRequest, Long userId) {
        log.info("Creating store for user id: {}", userId);

        if (storeRepository.existsByEmail(storeRequest.getEmail())) {
            throw new AlreadyExistsException("Store with this email already exists.");
        }

        VendorEntity vendor = vendorRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Store creation failed: No vendor profile for user id: {}", userId);
                    return new ResourceNotFoundException("Vendor profile not found. You must be a vendor to create a store.");
                });

        StoreEntity storeEntity = storeMapper.toStoreEntity(storeRequest);
        storeEntity.setVendor(vendor);
        storeEntity.setActive(true);

        StoreEntity savedStore = storeRepository.save(storeEntity);
        log.info("Store created successfully with id: {}", savedStore.getId());

        return storeMapper.toStoreResponse(savedStore);
    }

    @Transactional
    public StoreResponse fullUpdateStore(Long storeId, StoreRequest storeRequest) {
        log.info("Full update for store id: {}", storeId);

        StoreEntity storeEntity = getEntityById(storeId);

        if (!storeEntity.getEmail().equalsIgnoreCase(storeRequest.getEmail()) &&
                storeRepository.existsByEmail(storeRequest.getEmail())) {
            throw new AlreadyExistsException("Email is already taken by another store.");
        }

        storeEntity.setName(storeRequest.getName());
        storeEntity.setAddress(storeRequest.getAddress());
        storeEntity.setEmail(storeRequest.getEmail());
        storeEntity.setPhoneNumber(storeRequest.getPhoneNumber());

        StoreEntity updatedStore = storeRepository.save(storeEntity);
        log.info("Store updated successfully with id: {}", updatedStore.getId());

        return storeMapper.toStoreResponse(updatedStore);
    }

    @Transactional
    public void storeNameUpdate(Long storeId, String name) {
        log.info("Updating name for store id: {}", storeId);
        StoreEntity store = getEntityById(storeId);

        if (name == null || name.isBlank()) {
            throw new BadRequestException("Store name cannot be empty.");
        }

        store.setName(name);
        storeRepository.save(store);
    }

    @Transactional
    public void storeEmailUpdate(Long storeId, String email) {
        log.info("Updating email for store id: {}", storeId);
        StoreEntity store = getEntityById(storeId);

        if (email == null || !email.contains("@")) {
            throw new BadRequestException("Valid store email is required.");
        }

        if (!store.getEmail().equalsIgnoreCase(email) && storeRepository.existsByEmail(email)) {
            throw new AlreadyExistsException("Email is already registered by another store.");
        }

        store.setEmail(email);
        storeRepository.save(store);
    }

    @Transactional
    public void storeUpdateAddress(Long storeId, String address) {
        log.info("Updating address for store id: {}", storeId);
        StoreEntity store = getEntityById(storeId);

        if (address == null || address.isBlank()) {
            throw new BadRequestException("Address cannot be empty.");
        }
        store.setAddress(address);
        storeRepository.save(store);
    }

    @Transactional
    public void storePhoneUpdate(Long storeId, String phoneNumber) {
        log.info("Updating phone number for store id: {}", storeId);
        StoreEntity store = getEntityById(storeId);

        String azPhoneRegex = "^\\+994(10|50|51|55|70|77|99)[0-9]{7}$";
        if (phoneNumber == null || !phoneNumber.matches(azPhoneRegex)) {
            throw new BadRequestException("Invalid Azerbaijan phone number format. Use: +994XXXXXXXXX");
        }

        store.setPhoneNumber(phoneNumber);
        storeRepository.save(store);
    }

    @Transactional
    public void softDelete(Long storeId) {
        log.info("Deactivating store with id: {}", storeId);
        StoreEntity store = getEntityById(storeId);
        store.setActive(false);
        storeRepository.save(store);
    }


    @Transactional(readOnly = true)
    public StoreResponse getStoreById(Long storeId) {
        return storeMapper.toStoreResponse(getEntityById(storeId));
    }

    @Transactional(readOnly = true)
    public StoreResponse getStoreByName(String name) {
        log.info("Fetching store with name: {}", name);
        return storeRepository.findByName(name)
                .map(storeMapper::toStoreResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with name: " + name));
    }

    @Transactional(readOnly = true)
    public StoreResponse getStoreByPhoneNumber(String phoneNumber) {
        log.info("Fetching store with phone: {}", phoneNumber);
        return storeRepository.findByPhoneNumber(phoneNumber)
                .map(storeMapper::toStoreResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with phone number: " + phoneNumber));
    }

    @Transactional(readOnly = true)
    public List<StoreResponse> getAllActiveStoresList() {
        log.info("Fetching all active stores as a list");
        return storeRepository.findAllByActiveTrue().stream()
                .map(storeMapper::toStoreResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<StoreResponse> getAllActiveStores(Pageable pageable) {
        log.info("Fetching active stores with pagination");
        return storeRepository.findAllByActiveTrue(pageable)
                .map(storeMapper::toStoreResponse);
    }

    @Transactional(readOnly = true)
    public StoreResponse getStoreByUserId(Long userId) {
        log.info("Fetching store for user id: {}", userId);
        return storeRepository.findByVendorUserId(userId)
                .map(storeMapper::toStoreResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No store found associated with this user ID."));
    }

    @Transactional(readOnly = true)
    public List<StoreResponse> getStoresByVendorId(Long vendorId) {
        log.info("Fetching all stores for vendor id: {}", vendorId);
        return storeRepository.findAllByVendorId(vendorId).stream()
                .map(storeMapper::toStoreResponse)
                .collect(Collectors.toList());
    }

    private StoreEntity getEntityById(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + id));
    }
}
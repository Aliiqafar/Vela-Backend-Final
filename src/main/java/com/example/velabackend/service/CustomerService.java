package com.example.velabackend.service;

import com.example.velabackend.dto.request.CustomerRequest;
import com.example.velabackend.dto.response.CustomerResponse;
import com.example.velabackend.entity.CustomerEntity;
import com.example.velabackend.entity.UserEntity;
//import com.example.velabackend.enums.Role;
import com.example.velabackend.enums.UserRole;
import com.example.velabackend.exception.AlreadyExistsException;
import com.example.velabackend.exception.ResourceNotFoundException;
import com.example.velabackend.mapper.CustomerMapper;
import com.example.velabackend.repository.CustomerRepository;
import com.example.velabackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final CustomerMapper customerMapper;


    @Transactional
    public CustomerResponse createProfile(Long userId, CustomerRequest request) {
        log.info("Attempting to create customer profile for user ID: {}", userId);

        if (customerRepository.existsByUserId(userId)) {
            log.warn("Profile creation failed: User ID {} already has a customer profile", userId);
            throw new AlreadyExistsException("Customer profile already exists for this user");
        }

        if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            log.warn("Profile creation failed: Phone number {} is already in use", request.getPhoneNumber());
            throw new AlreadyExistsException("Phone number is already registered by another customer");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (user.getRole() != UserRole.CUSTOMER && user.getRole() != UserRole.ADMIN) {
            log.info("Updating user role from {} to CUSTOMER for user ID: {}", user.getRole(), userId);
            user.setRole(UserRole.CUSTOMER);
        }

        CustomerEntity customer = customerMapper.toEntity(request, user);
        CustomerEntity savedCustomer = customerRepository.save(customer);

        log.info("Successfully created customer profile and assigned CUSTOMER role for user ID: {}", userId);
        return customerMapper.toResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getProfileByUserId(Long userId) {
        log.info("Fetching customer profile for user ID: {}", userId);
        return customerRepository.findByUserId(userId)
                .map(customerMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user ID: " + userId));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getProfileByUsername(String username) {
        log.info("Fetching customer profile for username: {}", username);
        return customerRepository.findByUsername(username)
                .map(customerMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for username: " + username));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getProfileByEmail(String email) {
        log.info("Fetching customer profile for email: {}", email);
        return customerRepository.findByUserEmail(email)
                .map(customerMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No customer found associated with email: " + email));
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> searchByAddress(String address, Pageable pageable) {
        log.info("Searching customer profiles by address keyword: '{}'", address);
        return customerRepository.findAllByShippingAddressContainingIgnoreCase(address, pageable)
                .map(customerMapper::toResponse);
    }

    @Transactional
    public CustomerResponse updateProfile(Long userId, CustomerRequest request) {
        log.info("Starting detailed update for customer profile, User ID: {}", userId);

        CustomerEntity customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.error("Update failed: Customer profile not found for User ID: {}", userId);
                    return new ResourceNotFoundException("Customer profile not found");
                });

        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            log.debug("Updating username: {} -> {}", customer.getUsername(), request.getUsername());
            customer.setUsername(request.getUsername());
        }

        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()) {
            if (!customer.getPhoneNumber().equals(request.getPhoneNumber())) {
                if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                    log.warn("Update blocked: Phone number {} is already taken", request.getPhoneNumber());
                    throw new AlreadyExistsException("This phone number is already registered by another user");
                }
                log.debug("Updating phone number: {} -> {}", customer.getPhoneNumber(), request.getPhoneNumber());
                customer.setPhoneNumber(request.getPhoneNumber());
            }
        }

        if (request.getShippingAddress() != null && !request.getShippingAddress().isBlank()) {
            log.debug("Updating shipping address for User ID: {}", userId);
            customer.setShippingAddress(request.getShippingAddress());
        }


        log.info("Successfully updated customer profile for User ID: {}", userId);
        return customerMapper.toResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getDashboardStats(Long userId) {
        log.info("Fetching dashboard statistics for user ID: {}", userId);

        CustomerEntity customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        CustomerResponse response = customerMapper.toResponse(customer);

        if (customer.getUser() != null) {
            int totalRentals = (customer.getUser().getRentals() != null) ?
                    customer.getUser().getRentals().size() : 0;
            int totalFavorites = (customer.getUser().getFavorites() != null) ?
                    customer.getUser().getFavorites().size() : 0;

            response.setTotalRentals(totalRentals);
            response.setTotalFavorites(totalFavorites);

            log.debug("Stats for user {}: Rentals: {}, Favorites: {}", userId, totalRentals, totalFavorites);
        }

        return response;
    }

    @Transactional(readOnly = true)
    public boolean hasProfile(Long userId) {
        log.info("Checking if customer profile exists for user ID: {}", userId);
        return customerRepository.existsByUserId(userId);
    }


    @Transactional
    public void deactivateProfile(Long userId) {
        log.info("Attempting to deactivate profile for user ID: {}", userId);

        CustomerEntity customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        UserEntity user = customer.getUser();

        user.setActive(false);

        userRepository.save(user);
        log.info("Successfully deactivated user account and profile for user ID: {}", userId);
    }

}

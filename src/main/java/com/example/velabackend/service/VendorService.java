package com.example.velabackend.service;

import com.example.velabackend.dto.request.VendorRequest;
import com.example.velabackend.dto.response.VendorResponse;
//import com.example.velabackend.entity.Role;
import com.example.velabackend.entity.UserEntity;
import com.example.velabackend.entity.VendorEntity;
//import com.example.velabackend.enums.Role;
import com.example.velabackend.enums.UserRole;
import com.example.velabackend.enums.VendorStatus;
import com.example.velabackend.exception.AlreadyExistsException;
import com.example.velabackend.exception.ResourceNotFoundException;
import com.example.velabackend.mapper.VendorMapper;
import com.example.velabackend.repository.UserRepository;
import com.example.velabackend.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VendorService {

    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;
    private final VendorMapper vendorMapper;
    private final NotificationService notificationService;

    @Transactional
    public VendorResponse applyForVendor(Long userId, VendorRequest request) {
        log.info("Process started: Applying for vendor for userId: {}", userId);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Application failed: User not found with id: {}", userId);
                    return new ResourceNotFoundException("İstifadəçi tapılmadı.");
                });

        if (vendorRepository.findByUserId(userId).isPresent()) {
            log.warn("Application failed: User {} already has a vendor profile", userId);
            throw new AlreadyExistsException("Sizin artıq aktiv satıcı profiliniz və ya müraciətiniz mövcuddur.");
        }

        if (vendorRepository.existsByTaxNumber(request.getTaxNumber())) {
            log.warn("Application failed: Tax number {} already exists", request.getTaxNumber());
            throw new AlreadyExistsException("Bu VÖEN artıq sistemdə qeydiyyatdan keçib.");
        }

        if (!user.getRole().equals(UserRole.VENDOR)) {
            log.info("Updating user role to VENDOR for userId: {}", userId);
            user.setRole(UserRole.VENDOR);
            UserRole role = user.getRole();
        }

        VendorEntity vendor = vendorMapper.toEntity(request, user);
        VendorEntity savedVendor = vendorRepository.save(vendor);

        log.info("Application successful: Vendor created with id: {} for userId: {} and role updated",
                savedVendor.getId(), userId);

        return vendorMapper.toResponse(savedVendor);
    }
    @Transactional
    public VendorResponse updateStatus(Long vendorId, VendorStatus status) {
        log.info("Updating status for vendorId: {} to {}", vendorId, status);

        VendorEntity vendor = vendorRepository.findById(vendorId)
                .orElseThrow(() -> {
                    log.error("Update failed: Vendor not found with id: {}", vendorId);
                    return new ResourceNotFoundException("Satıcı profili tapılmadı.");
                });

        UserEntity user = vendor.getUser();

        if (status == VendorStatus.APPROVED) {
            log.info("Vendor APPROVED. Setting role to VENDOR for user: {}", user.getId());
            user.setRole(UserRole.VENDOR);
        }
        else if (status == VendorStatus.REJECTED || status == VendorStatus.BANNED) {
            log.info("Vendor {}/BANNED. Reverting role to CUSTOMER for user: {}", status, user.getId());
            user.setRole(UserRole.CUSTOMER);
        }
        else if (status == VendorStatus.PENDING) {
            log.info("Vendor set to PENDING. Ensuring role is CUSTOMER for user: {}", user.getId());
            user.setRole(UserRole.CUSTOMER);
        }

        vendor.setStatus(status);
        VendorEntity updatedVendor = vendorRepository.save(vendor);

        log.info("Status updated successfully. New Status: {}, New Role: {}", status, user.getRole());

        sendVendorStatusEmail(updatedVendor, status);

        return vendorMapper.toResponse(updatedVendor);
    }

    @Transactional(readOnly = true)
    public VendorResponse getVendorProfile(Long userId) {
        log.info("Fetching vendor profile for userId: {}", userId);

        VendorEntity vendor = vendorRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    log.warn("Profile fetch failed: No vendor found for userId: {}", userId);
                    return new ResourceNotFoundException("Bu istifadəçi üçün satıcı profili tapılmadı.");
                });

        return vendorMapper.toResponse(vendor);
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> getAllVendors(VendorStatus status) {
        log.info("Fetching all vendors with status: {}", status != null ? status : "ALL");
        List<VendorEntity> vendors = (status != null)
                ? vendorRepository.findAllByStatus(status)
                : vendorRepository.findAll();

        return vendors.stream()
                .map(vendorMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VendorResponse> searchVendors(String query) {
        log.info("Searching vendors with query: {}", query);
        return vendorRepository.searchVendors(query).stream()
                .map(vendorMapper::toResponse)
                .collect(Collectors.toList());
    }

    private void sendVendorStatusEmail(VendorEntity vendor, VendorStatus status) {
        log.info("Preparing status update email for vendor: {} ({})", vendor.getCompanyName(), status);

        String to = vendor.getUser().getEmail();
        String subject = "Vela Market - Hesab Statusunun Yenilənməsi";
        String companyName = vendor.getCompanyName();

        String body = "<html><body>" +
                "<h2>Salam, " + companyName + "!</h2>" +
                "<p>Vela Market platformasındakı müraciətiniz nəzərdən keçirildi.</p>" +
                "<p>Hazırkı statusunuz: <b style='color:blue;'>" + status + "</b></p>";

        if (status == VendorStatus.APPROVED) {
            body += "<p>Təbriklər! Artıq mağazalarınızı idarə edə və satışa başlaya bilərsiniz.</p>";
        } else if (status == VendorStatus.REJECTED) {
            body += "<p>Təəssüf ki, müraciətiniz kriteriyalarımıza uyğun gəlmədi.</p>";
        }

        body += "<br><p>Hörmətlə,<br><b>Vela Dəstək Komandası</b></p>" +
                "</body></html>";

        try {
            notificationService.sendEmail(to, subject, body);
            log.info("Notification sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send notification email to: {}. Error: {}", to, e.getMessage());
        }
    }
}
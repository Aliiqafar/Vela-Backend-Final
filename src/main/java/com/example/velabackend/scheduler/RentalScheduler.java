package com.example.velabackend.scheduler;

import com.example.velabackend.entity.RentalEntity;
import com.example.velabackend.enums.RentalStatus;
import com.example.velabackend.repository.RentalRepository;
import com.example.velabackend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RentalScheduler {

    private final RentalRepository rentalRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void checkExpirationsAndNotify() {
        log.info("Scheduler started: Checking for rentals ending in 24 hours...");

        LocalDateTime threshold = LocalDateTime.now().plusDays(1);

        List<RentalEntity> expiringRentals = rentalRepository
                .findAllByStatusAndEndDateBeforeAndReminderSentFalse(RentalStatus.ACTIVE, threshold);

        for (RentalEntity rental : expiringRentals) {
            try {
                sendDualNotifications(rental);
                rental.setReminderSent(true);
                rentalRepository.save(rental);
            } catch (Exception e) {
                log.error("Failed to process notification for Rental ID {}: {}", rental.getId(), e.getMessage());
            }
        }

        log.info("Scheduler finished. Processed {} rentals.", expiringRentals.size());
    }

    private void sendDualNotifications(RentalEntity rental) {
        String productName = rental.getProduct().getName();
        String customerUsername = rental.getCustomer().getUsername();

        String buyerEmail = rental.getCustomer().getEmail();
        String buyerSubject = "İcarə müddətiniz bitmək üzrədir!";
        String buyerContent = String.format(
                "<h2>Hörmətli %s</h2>" +
                        "<p>Sizin <b>%s</b> məhsulu üçün icarə müddətiniz 24 saat ərzində bitir.</p>" +
                        "<p>Zəhmət olmasa vaxtında qaytarmağı unutmayın!</p>",
                customerUsername, // 1-ci %s
                productName       // 2-ci %s
        );

        String vendorEmail = rental.getProduct().getStore().getVendor().getUser().getEmail();
        String vendorSubject = "Məhsulunuzun icarə müddəti bitir";
        String vendorContent = String.format(
                "<h2>Salam!</h2>" +
                        "<p>Mağazanızdakı <b>%s</b> məhsulu sabah geri qaytarılmalıdır.</p>" +
                        "<p>Müştəri (<b>%s</b>) ilə əlaqə saxlayıb təhvil-təslim vaxtını dəqiqləşdirə bilərsiniz.</p>",
                productName,
                customerUsername
        );

        notificationService.sendEmail(buyerEmail, buyerSubject, buyerContent);
        notificationService.sendEmail(vendorEmail, vendorSubject, vendorContent);

        log.info("Notifications triggered for Rental ID: {} (Buyer: {}, Vendor: {})",
                rental.getId(), buyerEmail, vendorEmail);
    }
}
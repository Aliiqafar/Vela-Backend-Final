package com.example.velabackend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            // email deyisilmelidi vela ucun
            helper.setFrom("vela.az.2m.@gmail.com", "Vela Support");

            mailSender.send(mimeMessage);
            log.info("Email successfully sent to: {}", to);
        } catch (MessagingException | UnsupportedEncodingException | RuntimeException e) {
            log.error("Error occurred while sending email to {}: {}", to, e.getMessage());
        }
    }
}
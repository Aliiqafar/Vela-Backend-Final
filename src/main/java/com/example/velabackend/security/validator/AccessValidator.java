package com.example.velabackend.security.validator;

import com.example.velabackend.entity.UserEntity;
import com.example.velabackend.enums.UserRole;
import com.example.velabackend.exception.DataExistException;
import com.example.velabackend.exception.InvalidDataException;
import com.example.velabackend.exception.NotFoundException;
import com.example.velabackend.repository.UserRepository;
import com.example.velabackend.util.ApiUtils;
import com.example.velabackend.util.PasswordUtils;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Component;

import java.nio.file.AccessDeniedException;

@Component
@RequiredArgsConstructor
public class AccessValidator {

    private final UserRepository userRepository;
    private final ApiUtils apiUtils;

    public void validateNewUser(String email, String password, String confirmPassword) {

        userRepository.findByEmail(email).ifPresent(existingEmail -> {
            throw new DataExistException("EMAIL_ALREADY_EXISTS");
        });

        if (!password.equals(confirmPassword)) {
            throw new InvalidDataException("MISMATCH_PASSWORDS");
        }
        if (PasswordUtils.isNotValidPassword(password)) {
            throw new InvalidDataException("INVALID_PASSWORD");
        }
    }

    public boolean isAdmin(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("USER_NOT_FOUND_BY_ID"));

        return user.getRole() == UserRole.ADMIN;
    }

    @SneakyThrows
    public void validateAdminOrOwnerAccess(Integer ownerId) {
        Integer currentUserId = apiUtils.getUserIdFromAuthentication();

        if (!currentUserId.equals(ownerId) && !isAdmin(Long.valueOf(currentUserId))) {
            throw new AccessDeniedException("HAVE_NO_ACCESS");
        }
    }

}

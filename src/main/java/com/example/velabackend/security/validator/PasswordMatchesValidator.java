package com.example.velabackend.security.validator;


import com.example.velabackend.dto.request.RegistrationCustomerRequest;
import com.example.velabackend.dto.request.RegistrationVendorRequest;
import com.example.velabackend.util.PasswordMatches;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {
    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context) {
        if (obj instanceof RegistrationVendorRequest request) {
            return request.getPassword().equals(request.getConfirmPassword());
        }

        if (obj instanceof RegistrationCustomerRequest request) {
            return request.getPassword().equals(request.getConfirmPassword());
        }

        return false;
    }
}
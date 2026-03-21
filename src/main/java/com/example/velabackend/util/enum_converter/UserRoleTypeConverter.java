package com.example.velabackend.util.enum_converter;

import com.example.velabackend.enums.UserRole;
import jakarta.persistence.AttributeConverter;
import org.springframework.stereotype.Component;

@Component
public class UserRoleTypeConverter implements AttributeConverter<UserRole,String> {
    @Override
    public String convertToDatabaseColumn(UserRole userRole) {
        return userRole.name();
    }

    @Override
    public UserRole convertToEntityAttribute(String s) {
        return UserRole.fromName(s);
    }
}


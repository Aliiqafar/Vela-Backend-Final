package com.example.velabackend.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
    CUSTOMER("ROLE_CUSTOMER"), //customer/user
    VENDOR("ROLE_VENDOR"), //vendor
    ADMIN("ROLE_ADMIN");

    private final String role;

    public static UserRole fromName(String name) {return UserRole.valueOf(name.toUpperCase());}
}

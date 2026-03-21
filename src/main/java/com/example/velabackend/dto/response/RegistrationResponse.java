package com.example.velabackend.dto.response;

import com.example.velabackend.dto.request.RoleDTO;
import com.example.velabackend.enums.RegistrationStatus;
import com.example.velabackend.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationResponse {

    private Long id;
    private String username;
    private String sector;
    private String email;

    private RegistrationStatus registrationStatus;
    private UserRole role;
    private String message;
}

package com.example.velabackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerRequest {
    @NotBlank(message = "Username cannot be blank")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+994(10|50|51|55|70|77|99)[0-9]{7}$",
            message = "Invalid Azerbaijan phone number format. Example: +994XXXXXXXXX")
    private String phoneNumber;

    @NotBlank(message = "Shipping address is required")
    @Size(max = 255, message = "Shipping address is too long")
    private String shippingAddress;
}

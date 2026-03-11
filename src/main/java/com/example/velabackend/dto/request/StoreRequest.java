package com.example.velabackend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StoreRequest {

    @NotBlank(message = "Store name is required")
    @Size(min = 3, max = 50, message = "Store name must be between 3 and 50 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+994(10|50|51|55|70|77|99)[0-9]{7}$",
            message = "Please provide a valid Azerbaijan phone number (e.g., +994101234567)")
    private String phoneNumber;
}

package com.example.velabackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorRequest {
    @NotBlank(message = "Company name cannot be empty.")
    private String companyName;

    @NotBlank(message = "VOEN(TIN) cannot be empty.")
    @Size(min = 8, max = 15, message = "Voen(TIN) format is incorrect")
    private String taxNumber;

    private String description;
}

package com.internshipportal.identity.profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProfileRequest(
        @NotBlank(message = "Programme is required") @Size(max = 120, message = "Programme must be at most 120 characters") String programme,
        @NotEmpty(message = "At least one skill is required") @Size(max = 20, message = "You can add at most 20 skills") List<@NotBlank(message = "Skill cannot be blank") @Size(max = 60, message = "Each skill must be at most 60 characters") String> skills,
        @NotBlank(message = "Phone number is required") @Pattern(regexp = "^[+0-9() -]{7,20}$", message = "Phone number must contain 7-20 valid characters") String phone,
        @NotBlank(message = "Contact email is required") @Email(message = "Enter a valid contact email") @Size(max = 254, message = "Email is too long") String contactEmail) {}

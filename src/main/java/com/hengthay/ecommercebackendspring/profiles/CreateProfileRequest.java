package com.hengthay.ecommercebackendspring.profiles;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class CreateProfileRequest {
    @NotBlank(message = "Full name is required.")
    @Size(max = 255, message = "Full name should be less than 255 characters.")
    private String fullName;

    @Size(max = 50, message = "Phone number should be less than 50 digits.")
    private String phoneNumber;

    @Email(message = "Email format should be johndoe@gmail.com")
    @Size(max = 100, message = "Email should be less than 100 characters.")
    private String email;
}

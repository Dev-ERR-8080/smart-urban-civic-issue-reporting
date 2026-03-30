package org.example.iam_service.model.DTO;

import jakarta.validation.constraints.*;
import jakarta.ws.rs.DefaultValue;
import lombok.Data;
import org.springframework.stereotype.Component;

@Data

public class RegisterRequest {

    @NotBlank(message = "Username cannot be empty")
    @Size(min = 4, max = 50)
    private String userName;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Invalid email format")
    private String userEmailId;

    @NotNull(message = "Name cant be empty")
    @Size(min = 4, max=50)
    private String userFullName;

    @DefaultValue("EN")
    private String preferredLanguage;

    @NotNull(message = "Address cant be empty")
    @Size(min= 10)
    private String address;

    @NotNull(message = "Phone number cant be empty")
    @Digits(integer = 10, fraction = 0, message = "Number must be exactly 10 digits")
    private Long phoneNumber;


    @NotBlank(message = "Password cannot be empty")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String pfpUrl;
}

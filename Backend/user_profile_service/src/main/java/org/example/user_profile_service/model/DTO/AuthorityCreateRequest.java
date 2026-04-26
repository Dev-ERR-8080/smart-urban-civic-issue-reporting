package org.example.user_profile_service.model.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.user_profile_service.model.Role;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorityCreateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email")
    @NotBlank(message = "Email is required")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Invalid phone number")
    private String phone;

    @NotNull(message = "Role is required")
    private Role role;

    @NotBlank(message = "WardId is required")
    private String wardId;
}

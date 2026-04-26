package org.example.user_profile_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.user_profile_service.model.Role;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorityResponse {
    private Long id;
    private String name;
    private Role role;
    private String wardId;


}

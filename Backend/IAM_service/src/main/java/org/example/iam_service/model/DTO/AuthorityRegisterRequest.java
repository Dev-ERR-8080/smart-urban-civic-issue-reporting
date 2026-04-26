package org.example.iam_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthorityRegisterRequest {

    private String name;
    private String password;
    private String email;
    private String phone;
    private String role;
    private String wardId;
}
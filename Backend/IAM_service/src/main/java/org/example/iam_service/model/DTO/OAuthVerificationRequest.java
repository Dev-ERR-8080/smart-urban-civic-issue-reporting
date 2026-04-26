package org.example.iam_service.model.DTO;

import lombok.Data;

@Data
public class OAuthVerificationRequest {
    String userEmailId;
    String name;
    String picture;
}

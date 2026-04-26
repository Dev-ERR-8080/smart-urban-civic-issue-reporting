package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;

@Data
@AllArgsConstructor
public class WardMapping {

    @Id
    private String hexId;
    private String wardName;

}

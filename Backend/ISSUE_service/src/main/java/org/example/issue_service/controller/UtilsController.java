package org.example.issue_service.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.issue_service.utils.Helpers;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.fasterxml.jackson.databind.ObjectMapper; // Ensure this import

@RestController
@RequestMapping("/api/admin/utils")
public class UtilsController {

    private final Helpers helpers;
    private final ObjectMapper objectMapper; // Use Spring's built-in mapper

    public UtilsController(Helpers helpers, ObjectMapper objectMapper) {
        this.helpers = helpers;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/seed-wards")
    public ResponseEntity<String> seedWards(@RequestBody Object geoJsonBody) {
        try {
            // Convert the parsed object back to a raw JSON string
            String geoJsonString = objectMapper.writeValueAsString(geoJsonBody);

            helpers.seedH3Wards(geoJsonString);
            return ResponseEntity.ok("Seeding successful!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}
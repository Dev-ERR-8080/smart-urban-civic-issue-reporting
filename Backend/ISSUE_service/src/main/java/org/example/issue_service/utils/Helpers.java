package org.example.issue_service.utils;

import com.uber.h3core.H3Core;
import com.uber.h3core.util.LatLng;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.issue_service.model.DTO.WardMapping;
import org.example.issue_service.repository.WardMappingRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Helpers {

    private final WardMappingRepository h3MappingRepository;

    public Helpers(WardMappingRepository h3MappingRepository) {
        this.h3MappingRepository = h3MappingRepository;
    }

    public void seedH3Wards(String geoJsonContent) throws Exception {

        H3Core h3 = H3Core.newInstance();
        ObjectMapper mapper = new ObjectMapper();

        JsonNode root = mapper.readTree(geoJsonContent);
        JsonNode features = root.get("features");

        List<WardMapping> allMappings = new ArrayList<>();

        for (JsonNode feature : features) {

            // ✅ FIX 1: Correct property name
            String wardName = feature.get("properties").get("WARD_NO").asText();

            JsonNode geometry = feature.get("geometry");
            JsonNode coordinates = geometry.get("coordinates");

            // ✅ Handle Polygon (first ring only)
            JsonNode polygon = coordinates.get(0);

            List<LatLng> polygonPoints = new ArrayList<>();

            for (JsonNode point : polygon) {

                double longitude = point.get(0).asDouble();
                double latitude = point.get(1).asDouble();

                // Ignore 3rd value (altitude)
                polygonPoints.add(new LatLng(latitude, longitude));
            }

            // ✅ FIX 2: Correct return type (Long)
            List<Long> hexIds = h3.polygonToCells(polygonPoints, null, 9);

            for (Long hexId : hexIds) {
                String hexString = h3.h3ToString(hexId);   // ✅ CONVERT
                allMappings.add(new WardMapping(hexString, wardName));
            }
        }

        // ✅ FIX 3: Batch save (VERY IMPORTANT)
        h3MappingRepository.saveAll(allMappings);
    }
}
package com.example.travel.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class GeoClient {
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.api.geocoding.key:}")
    private String geoApiKey;

    // Use OpenCage if key provided, else use Nominatim (no key) for simplicity
    public List<Map<String, Object>> geocode(String query) {
        if (geoApiKey != null && !geoApiKey.isBlank()) {
            String url = "https://api.opencagedata.com/geocode/v1/json?q=" + query + "&key=" + geoApiKey + "&limit=5";
            Map body = restTemplate.getForObject(url, Map.class);
            return (List<Map<String, Object>>) body.getOrDefault("results", List.of());
        } else {
            String url = "https://nominatim.openstreetmap.org/search?format=json&q=" + query;
            ResponseEntity<List> resp = restTemplate.getForEntity(url, List.class);
            return resp.getBody();
        }
    }
}



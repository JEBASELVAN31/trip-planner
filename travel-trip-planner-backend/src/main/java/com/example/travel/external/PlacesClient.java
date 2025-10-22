package com.example.travel.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class PlacesClient {
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.api.places.key:}")
    private String placesKey;

    // Prefer OpenTripMap if an API key is provided; otherwise fall back to Overpass (no key required)
    public List<Map<String, Object>> getNearbyPlaces(double lat, double lon, int radiusMeters) {
        if (placesKey != null && !placesKey.isBlank()) {
            String url = "https://api.opentripmap.com/0.1/en/places/radius?radius=" + radiusMeters +
                    "&lon=" + lon + "&lat=" + lat + "&apikey=" + placesKey + "&format=json&limit=20";
            ResponseEntity<List> resp = restTemplate.getForEntity(url, List.class);
            return resp.getBody();
        }

        // Overpass API: query common POI categories around latitude/longitude within radius
        String overpassUrl = "https://overpass-api.de/api/interpreter";
        String query = "[out:json][timeout:25];("
                + "node(around:" + radiusMeters + "," + lat + "," + lon + ")[tourism];"
                + "node(around:" + radiusMeters + "," + lat + "," + lon + ")[amenity];"
                + "node(around:" + radiusMeters + "," + lat + "," + lon + ")[leisure];"
                + ");out body;";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.add(HttpHeaders.USER_AGENT, "travel-trip-planner/1.0 (demo)");
        HttpEntity<String> entity = new HttpEntity<>("data=" + query, headers);
        Map body = restTemplate.postForObject(overpassUrl, entity, Map.class);
        return (List<Map<String, Object>>) body.getOrDefault("elements", List.of());
    }
}



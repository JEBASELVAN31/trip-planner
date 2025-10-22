package com.example.travel.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class WeatherClient {
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${app.api.weather.key:}")
    private String apiKey;

    // Simple wrapper for Open-Meteo (no api key) fallback if key is blank
    public Map<String, Object> getCurrentWeather(double lat, double lon) {
        try {
            if (apiKey == null || apiKey.isBlank()) {
                String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon + "&current_weather=true";
                ResponseEntity<Map> resp = restTemplate.getForEntity(url, Map.class);
                return resp.getBody();
            }
            // Example for WeatherAPI if key provided
            String url = "https://api.weatherapi.com/v1/current.json?key=" + apiKey + "&q=" + lat + "," + lon;
            ResponseEntity<Map> resp = restTemplate.getForEntity(url, Map.class);
            return resp.getBody();
        } catch (RestClientException e) {
            throw e;
        }
    }
}



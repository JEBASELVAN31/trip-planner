package com.example.travel.api;

import com.example.travel.external.GeoClient;
import com.example.travel.external.PlacesClient;
import com.example.travel.external.WeatherClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ExternalApiController {
    private final WeatherClient weatherClient;
    private final GeoClient geoClient;
    private final PlacesClient placesClient;

    public ExternalApiController(WeatherClient weatherClient, GeoClient geoClient, PlacesClient placesClient) {
        this.weatherClient = weatherClient;
        this.geoClient = geoClient;
        this.placesClient = placesClient;
    }

    @GetMapping("/weather")
    public Map<String, Object> weather(@RequestParam("lat") double lat, @RequestParam("lon") double lon) {
        return weatherClient.getCurrentWeather(lat, lon);
    }

    @GetMapping("/geocode")
    public List<Map<String, Object>> geocode(@RequestParam("q") String q) {
        return geoClient.geocode(q);
    }

    @GetMapping("/places")
    public List<Map<String, Object>> places(
            @RequestParam("lat") double lat,
            @RequestParam("lon") double lon,
            @RequestParam(value = "radius", defaultValue = "2000") int radius) {
        return placesClient.getNearbyPlaces(lat, lon, radius);
    }
}



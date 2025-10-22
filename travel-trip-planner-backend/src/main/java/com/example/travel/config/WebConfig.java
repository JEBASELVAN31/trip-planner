package com.example.travel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] raw = allowedOrigins.split(",");
        // sanitize values: trim spaces and quotes
        for (int i = 0; i < raw.length; i++) {
            raw[i] = raw[i].trim().replaceAll("^\"|\"$", "");
        }

        boolean hasWildcard = false;
        for (String s : raw) {
            if ("*".equals(s)) { hasWildcard = true; break; }
        }

        var mapping = registry.addMapping("/**")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");

        if (hasWildcard) {
            // Use patterns to support wildcard with credentials
            mapping.allowedOriginPatterns("*")
                   .allowCredentials(true);
        } else {
            // Also add 'null' to support file:// origins during local testing
            String[] withNull = new String[raw.length + 1];
            System.arraycopy(raw, 0, withNull, 0, raw.length);
            withNull[raw.length] = "null";
            mapping.allowedOrigins(withNull)
                   .allowCredentials(true);
        }
    }
}



package com.projectgate.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class WebConfig {

    /** Configurable via the {@code app.cors.allowed-origin} property. */
    @Value("${app.cors.allowed-origin:http://localhost:5173}")
    private String allowedOrigin;

    /*
     * =========================================================================
     *  >>> CORS CONFIGURATION <<<
     *  -------------------------------------------------------------------------
     *  THIS is where Cross-Origin Resource Sharing is configured.
     *
     *  The projectgate front-end runs on the Vite dev server (default
     *  http://localhost:5173), a different origin than this server
     *  (http://localhost:8080). Without these headers the browser would block
     *  the GraphQL requests to /projects.
     *
     *  A servlet-level CorsFilter is used (rather than WebMvc addCorsMappings)
     *  so it also covers Spring for GraphQL's functional /projects endpoint,
     *  including the OPTIONS pre-flight request.
     *
     *  The allowed origin is configurable via the `app.cors.allowed-origin`
     *  property in application.properties (or an environment variable).
     * =========================================================================
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigin));
        config.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Apply the policy to the GraphQL endpoint (and any sub-paths).
        source.registerCorsConfiguration("/projects/**", config);
        source.registerCorsConfiguration("/projects", config);

        return new CorsFilter(source);
    }
}

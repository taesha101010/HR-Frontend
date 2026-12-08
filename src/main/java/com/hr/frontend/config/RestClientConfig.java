
package com.hr.frontend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient backendRestClient(
            @Value("${backend.api.base-url}") String backendBaseUrl) {

        return RestClient.builder()
                .baseUrl(backendBaseUrl)
                .build();
    }
}


package com.hr.frontend.service;

import com.hr.frontend.dto.RegionResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

@Service
public class RegionService {

    private final RestClient restClient;

    public RegionService(RestClient backendRestClient) {
        this.restClient = backendRestClient;
    }

    // Get all regions
    public List<RegionResponse> getAllRegions() {

        RegionResponse[] regions = restClient
                .get()
                .uri("/api/regions")
                .retrieve()
                .body(RegionResponse[].class);

        if (regions == null) {
            return List.of();
        }

        return Arrays.asList(regions);
    }

    // Get region by ID
    public RegionResponse getRegionById(String id) {

        return restClient
                .get()
                .uri("/api/regions/{id}", id)
                .retrieve()
                .body(RegionResponse.class);
    }
}

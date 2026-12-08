package com.hr.frontend.service;

import com.hr.frontend.dto.member4.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.*;

@Service
public class Member4Service {
    private final RestClient client;
    public Member4Service(RestClient backendRestClient) { this.client = backendRestClient; }

    public List<RegionResponse> getRegions() {
        RegionResponse[] rows = client.get().uri("/api/regions").retrieve().body(RegionResponse[].class);
        return rows == null ? List.of() : Arrays.asList(rows);
    }
    public RegionResponse getRegion(BigDecimal id) {
        return client.get().uri("/api/regions/{id}", id).retrieve().body(RegionResponse.class);
    }
    public RegionHierarchyResponse getHierarchy(BigDecimal id) {
        return client.get().uri("/api/regions/{id}/hierarchy", id).retrieve().body(RegionHierarchyResponse.class);
    }
    public List<RegionEmployeeResponse> getEmployees(BigDecimal id) {
        RegionEmployeeResponse[] rows = client.get().uri("/api/regions/{id}/employees_details", id).retrieve().body(RegionEmployeeResponse[].class);
        return rows == null ? List.of() : Arrays.asList(rows);
    }
    public List<LocationHierarchyResponse> getRegionLocations(BigDecimal id) {
        LocationHierarchyResponse[] rows = client.get().uri("/api/regions/{id}/locations", id).retrieve().body(LocationHierarchyResponse[].class);
        return rows == null ? List.of() : Arrays.asList(rows);
    }
    public void createRegion(RegionRequest request) { client.post().uri("/api/regions").body(request).retrieve().toBodilessEntity(); }
    public void updateRegion(BigDecimal id, RegionUpdateRequest request) { client.put().uri("/api/regions/{id}", id).body(request).retrieve().toBodilessEntity(); }
    public void createCountry(CountryRequest request) { client.post().uri("/api/countries").body(request).retrieve().toBodilessEntity(); }
    public void updateCountry(String id, CountryUpdateRequest request) { client.put().uri("/api/countries/{id}", id).body(request).retrieve().toBodilessEntity(); }
    public void createLocation(LocationRequest request) { client.post().uri("/api/locations").body(request).retrieve().toBodilessEntity(); }
    public void updateLocation(BigDecimal id, LocationUpdateRequest request) { client.put().uri("/api/locations/{id}", id).body(request).retrieve().toBodilessEntity(); }
}

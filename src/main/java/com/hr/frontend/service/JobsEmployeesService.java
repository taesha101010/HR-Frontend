package com.hr.frontend.service;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class JobsEmployeesService {

    private final RestClient client;

    public JobsEmployeesService(RestClient backendRestClient) {
        this.client = backendRestClient;
    }

    // Fetch data from the backend API
    public List<Map<String, Object>> read(String path) {
        return Objects.requireNonNull(
                client.get()
                        .uri(path)
                        .retrieve()
                        .body(new ParameterizedTypeReference<
                                List<Map<String, Object>>>() {})
        );
    }

    // Send POST for creation or PUT for updating records
    public void write(String path, Map<String, Object> body, boolean update) {
        (update ? client.put() : client.post())
                .uri(path)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }
}

package com.hr.frontend.service;

import com.hr.frontend.dto.member1.CreateDepartmentRequest;
import com.hr.frontend.dto.member1.UpdateDepartmentRequest;
import com.hr.frontend.dto.member1.DepartmentResponse;
import com.hr.frontend.dto.member1.DepartmentPageResponse;
import com.hr.frontend.dto.member1.DepartmentEmployeePageResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
public class DepartmentService {

    private final RestClient restClient;

    public DepartmentService(RestClient backendRestClient) {
        this.restClient = backendRestClient;
    }

    // API 1 & 2:
    // List departments with pagination and optional search.
    public DepartmentPageResponse getDepartments(
            int page,
            String search
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/departments")
                        .queryParam("page", page)
                        .queryParamIfPresent(
                                "search",
                                java.util.Optional.ofNullable(search)
                                        .map(String::trim)
                                        .filter(value -> !value.isEmpty())
                        )
                        .build())
                .retrieve()
                .body(DepartmentPageResponse.class);
    }

    // API 3:
    // Fetch department details by ID.
    public DepartmentResponse getDepartmentById(
            BigDecimal departmentId
    ) {
        return restClient
                .get()
                .uri(
                        "/api/departments/{departmentId}",
                        departmentId
                )
                .retrieve()
                .body(DepartmentResponse.class);
    }

    // API 4:
    // Create a new department.
    public DepartmentResponse createDepartment(
            CreateDepartmentRequest request
    ) {
        return restClient
                .post()
                .uri("/api/departments")
                .body(request)
                .retrieve()
                .body(DepartmentResponse.class);
    }

    // API 5:
    // Update an existing department.
    public DepartmentResponse updateDepartment(
            BigDecimal departmentId,
            UpdateDepartmentRequest request
    ) {
        return restClient
                .put()
                .uri(
                        "/api/departments/{departmentId}",
                        departmentId
                )
                .body(request)
                .retrieve()
                .body(DepartmentResponse.class);
    }

    // API 6:
    // Get employees belonging to a department.
    public DepartmentEmployeePageResponse getEmployeesByDepartment(
            BigDecimal departmentId,
            int page
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        return restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(
                                "/api/departments/{departmentId}/employees"
                        )
                        .queryParam("page", page)
                        .build(departmentId))
                .retrieve()
                .body(DepartmentEmployeePageResponse.class);
    }
}

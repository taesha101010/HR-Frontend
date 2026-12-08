package com.hr.frontend.service;

import com.hr.frontend.dto.member2.*;
import com.hr.frontend.dto.member2.LookupOptions.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.*;

@Service
public class EmployeeApiService {
    private final RestClient client;
    public EmployeeApiService(@Qualifier("backendRestClient") RestClient client) { this.client = client; }

    public PageResponse<EmployeeListResponse> getEmployees(int page, int size, String search) {
        return required(client.get().uri(builder -> {
            builder.path("/api/employees").queryParam("page", page).queryParam("size", size);
            if (search != null && !search.isBlank()) {
                return builder.queryParam("search", "{search}").build(Map.of("search", search));
            }
            return builder.build();
        }).retrieve().body(new ParameterizedTypeReference<PageResponse<EmployeeListResponse>>() {}));
    }
    public EmployeeResponse getEmployee(BigDecimal id) {
        return required(client.get().uri("/api/employees/{id}", id.toPlainString()).retrieve().body(EmployeeResponse.class));
    }
    public PageResponse<JobHistoryResponse> getJobHistory(BigDecimal id, int page, int size) {
        return required(client.get().uri(b -> b.path("/api/employees/{id}/job-history")
                .queryParam("page", page).queryParam("size", size).build(id.toPlainString()))
                .retrieve().body(new ParameterizedTypeReference<PageResponse<JobHistoryResponse>>() {}));
    }
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        return required(client.post().uri("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .body(request).retrieve().body(EmployeeResponse.class));
    }
    public EmployeeResponse updateEmployee(BigDecimal id, EmployeeRequest request) {
        return required(client.put().uri("/api/employees/{id}", id.toPlainString()).contentType(MediaType.APPLICATION_JSON)
                .body(request).retrieve().body(EmployeeResponse.class));
    }
    // Only accept the numeric reference from our own API contract; never follow an arbitrary URL.
    public static BigDecimal employeeId(String url) {
        if (url == null || !url.matches("/api/employees/[0-9]{1,6}(?:\\.0+)?")) {
            throw new IllegalStateException("Invalid employee reference returned by backend");
        }
        BigDecimal id = new BigDecimal(url.substring("/api/employees/".length()));
        if (id.signum() <= 0) throw new IllegalStateException("Invalid employee reference");
        return id.setScale(0);
    }
    public LookupOptions getOptions(BigDecimal excludeId) {
        List<JobOption> jobs = required(client.get().uri("/api/jobs").retrieve()
                .body(new ParameterizedTypeReference<List<JobOption>>() {}));
        List<DepartmentOption> departments = getDepartments();
        List<ManagerOption> managers = new ArrayList<>();
        int page = 0;
        PageResponse<EmployeeListResponse> result;
        do {
            result = getEmployees(page++, 100, null);
            for (EmployeeListResponse employee : result.content()) {
                BigDecimal id = employeeId(employee.employeeUrl());
                if (excludeId == null || id.compareTo(excludeId) != 0) {
                    managers.add(new ManagerOption(id, employee.fullName(), employee.email()));
                }
            }
        } while (page < result.totalPages());
        return new LookupOptions(jobs, departments, managers);
    }
    // Develop returns a paginated object; older feature builds return a plain array.
    // Keep this compatibility adapter local to Member 2 and fetch every department page.
    private List<DepartmentOption> getDepartments() {
        List<DepartmentOption> departments = new ArrayList<>();
        int page = 0;
        while (true) {
            final int requestedPage = page;
            Object response = required(client.get()
                    .uri(b -> b.path("/api/departments")
                            .queryParam("page", requestedPage).build())
                    .retrieve().body(Object.class));

            if (response instanceof List<?> legacyList && page == 0) {
                appendDepartments(departments, legacyList);
                return departments;
            }
            if (!(response instanceof Map<?, ?> result)
                    || !(result.get("content") instanceof List<?> content)
                    || !(result.get("currentPage") instanceof Number currentPage)
                    || !(result.get("totalPages") instanceof Number totalPages)
                    || currentPage.intValue() != page || totalPages.intValue() < 0) {
                throw new IllegalStateException("Unexpected department API response for page " + page);
            }
            appendDepartments(departments, content);
            if (++page >= totalPages.intValue()) return departments;
        }
    }

    private static void appendDepartments(List<DepartmentOption> target, List<?> records) {
        for (Object record : records) {
            if (!(record instanceof Map<?, ?> department)
                    || !(department.get("departmentId") instanceof Number id)
                    || !(department.get("departmentName") instanceof String name)
                    || name.isBlank()) {
                throw new IllegalStateException("Invalid department lookup record");
            }
            target.add(new DepartmentOption(new BigDecimal(id.toString()), name));
        }
    }

    private static <T> T required(T result) {
        if (result == null) throw new IllegalStateException("Backend returned an empty response");
        return result;
    }
}

package com.hr.frontend.service;

import com.hr.frontend.dto.member3.EmployeeManagerPageResponse;
import com.hr.frontend.dto.member3.EmployeeManagerRequest;
import com.hr.frontend.dto.member3.EmployeeManagerResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.*;

@Service
public class EmployeeManagerService {
    private final RestClient client;
    public EmployeeManagerService(RestClient backendRestClient) { this.client = backendRestClient; }
    public EmployeeManagerPageResponse getPage(int page, int size) {
        return Objects.requireNonNull(client.get().uri("/api/employee?page={page}&size={size}", page, size)
                .retrieve().body(EmployeeManagerPageResponse.class));
    }
    public List<EmployeeManagerResponse> getAllEmployees() {
        List<EmployeeManagerResponse> result = new ArrayList<>();
        for (int page = 0; ; page++) {
            var response = getPage(page, 100);
            result.addAll(response.content());
            if (response.last() || response.content().isEmpty()) return result;
        }
    }
    public EmployeeManagerResponse getEmployee(BigDecimal id) {
        return getAllEmployees().stream().filter(e -> e.employeeId().compareTo(id) == 0)
                .findFirst().orElseThrow(() -> new NoSuchElementException("Employee not found: " + id));
    }
    public List<EmployeeManagerResponse> getReports(BigDecimal id) {
        var data = client.get().uri("/api/employee/{id}/reports", id).retrieve().body(EmployeeManagerResponse[].class);
        return data == null ? List.of() : Arrays.asList(data);
    }
    public EmployeeManagerResponse getManager(BigDecimal id) {
        return client.get().uri("/api/employee/{id}/manager", id).retrieve().body(EmployeeManagerResponse.class);
    }
    public List<EmployeeManagerResponse> getEligibleManagers(BigDecimal id) {
        var data = client.get().uri("/api/employee/{id}/eligible-managers", id).retrieve().body(EmployeeManagerResponse[].class);
        return data == null ? List.of() : Arrays.asList(data);
    }
    public void updateManager(BigDecimal id, BigDecimal managerId) {
        client.put().uri("/api/employee/{id}/manager", id).body(new EmployeeManagerRequest(managerId)).retrieve().toBodilessEntity();
    }
    public void assignManager(BigDecimal id, BigDecimal managerId) {
        client.post().uri("/api/employee/{id}/manager", id)
                .body(new EmployeeManagerRequest(managerId))
                .retrieve().toBodilessEntity();
    }
}

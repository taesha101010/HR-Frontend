package com.hr.frontend.dto.member2;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
public record LookupOptions(List<JobOption> jobs, List<DepartmentOption> departments, List<ManagerOption> managers) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record JobOption(String jobId, String jobTitle) {}
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DepartmentOption(BigDecimal departmentId, String departmentName) {}
    public record ManagerOption(BigDecimal employeeId, String fullName, String email) {}
}

package com.hr.frontend.dto.member2;

import java.math.BigDecimal;
import java.time.LocalDate;

// No separate primary-key or foreign-key fields in the display response.
public record EmployeeResponse(
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phoneNumber,
        LocalDate hireDate,
        String jobTitle,
        BigDecimal salary,
        BigDecimal commissionPct,
        String managerName,
        String departmentName,
        String employeeUrl,
        String jobHistoryUrl) {
}

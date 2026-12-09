package com.hr.frontend.dto.member2;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeListResponse(
        long srNo,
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

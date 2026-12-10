package com.hr.frontend.dto.member3;

import java.math.BigDecimal;

public record EmployeeManagerResponse(
        BigDecimal employeeId,
        String employeeName,
        String email,
        BigDecimal managerId,
        String managerName,
        String department,
        long reportCount
) {
}
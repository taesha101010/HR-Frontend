package com.hr.frontend.dto.member1;

import java.math.BigDecimal;

public record DepartmentResponse(
        BigDecimal departmentId,
        String departmentName,
        String managerName,
        String locationName
) {
}

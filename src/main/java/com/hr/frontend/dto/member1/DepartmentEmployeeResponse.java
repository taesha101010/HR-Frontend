package com.hr.frontend.dto.member1;

import java.math.BigDecimal;

public record DepartmentEmployeeResponse(

        String employeeName,

        String email,

        String jobTitle,

        BigDecimal salary

) {
}

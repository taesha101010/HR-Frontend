package com.hr.frontend.dto.member1;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateDepartmentRequest(

        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        @Digits(
                integer = 4,
                fraction = 0,
                message = "Department ID must be a whole number with at most 4 digits"
        )
        BigDecimal departmentId,

        @NotBlank(message = "Department name is required")
        @Size(
                max = 30,
                message = "Department name cannot exceed 30 characters"
        )
        String departmentName,

        @Positive(message = "Manager ID must be positive")
        @Digits(integer = 6, fraction = 0)
        BigDecimal managerId,

        @Positive(message = "Location ID must be positive")
        @Digits(integer = 4, fraction = 0)
        BigDecimal locationId

) {
}

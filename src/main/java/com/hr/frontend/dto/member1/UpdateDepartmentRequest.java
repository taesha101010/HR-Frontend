package com.hr.frontend.dto.member1;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateDepartmentRequest(

        @NotBlank(message = "Department name is required")
        @Size(
                max = 30,
                message = "Department name cannot exceed 30 characters"
        )
        @Pattern(
                regexp = "^[A-Za-z ]+$",
                message = "Department name must contain only letters and spaces"
        )
        String departmentName,

        @Positive(message = "Manager ID must be positive")
        @Digits(
                integer = 6,
                fraction = 0,
                message = "Manager ID must be a whole number with at most 6 digits"
        )
        BigDecimal managerId,

        @Positive(message = "Location ID must be positive")
        @Digits(
                integer = 4,
                fraction = 0,
                message = "Location ID must be a whole number with at most 4 digits"
        )
        BigDecimal locationId

) {
}

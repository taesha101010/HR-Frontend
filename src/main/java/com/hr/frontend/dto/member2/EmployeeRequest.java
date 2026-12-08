package com.hr.frontend.dto.member2;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// The HR schema stores a manually assigned numeric employee primary key.
// Required on POST; optional on PUT (when provided, must match the URL).
public record EmployeeRequest(
        @Positive @Digits(integer = 6, fraction = 0) BigDecimal employeeId,
        @Size(max = 20) String firstName,
        @NotBlank @Size(max = 25) String lastName,
        @NotBlank @Size(max = 25) String email,
        @Size(max = 20) String phoneNumber,
        @NotNull @PastOrPresent LocalDate hireDate,
        @NotBlank @Size(max = 10) String jobId,
        @Positive @Digits(integer = 6, fraction = 2) BigDecimal salary,
        @DecimalMin("0.00") @DecimalMax("0.99") @Digits(integer = 0, fraction = 2) BigDecimal commissionPct,
        @Positive @Digits(integer = 6, fraction = 0) BigDecimal managerId,
        @Positive @Digits(integer = 4, fraction = 0) BigDecimal departmentId) {}

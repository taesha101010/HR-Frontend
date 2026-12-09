package com.hr.frontend.dto.member2;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// The HR schema stores a manually assigned numeric employee primary key.
// Required on POST; optional on PUT (when provided, must match the URL).
public record EmployeeRequest(
        @Positive @Digits(integer = 6, fraction = 0) BigDecimal employeeId,
        @NotBlank(message = "First name is required") @Size(max = 20) @Pattern(regexp = "^[a-zA-Z ]+$", message = "First name must contain only letters") String firstName,
        @NotBlank @Size(max = 25) @Pattern(regexp = "^[a-zA-Z ]+$", message = "Last name must contain only letters") String lastName,
        @NotBlank @Size(max = 25) @Email(message = "Enter a valid email address") @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$", message = "Email must end with @gmail.com") String email,
        @NotBlank(message = "Mobile number is required") @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must contain exactly 10 digits") String phoneNumber,
        @NotNull @PastOrPresent LocalDate hireDate,
        @NotBlank @Size(max = 10) String jobId,
        @Positive @Digits(integer = 6, fraction = 2) BigDecimal salary,
        @DecimalMin("0.00") @DecimalMax("0.99") @Digits(integer = 0, fraction = 2) BigDecimal commissionPct,
        @Positive @Digits(integer = 6, fraction = 0) BigDecimal managerId,
        @Positive @Digits(integer = 4, fraction = 0) BigDecimal departmentId) {}

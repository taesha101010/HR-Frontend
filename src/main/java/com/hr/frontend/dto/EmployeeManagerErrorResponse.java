package com.hr.frontend.dto;

public record EmployeeManagerErrorResponse(
        int status,
        String message
) {}
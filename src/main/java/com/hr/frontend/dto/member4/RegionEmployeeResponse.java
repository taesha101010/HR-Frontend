package com.hr.frontend.dto.member4;
import java.math.BigDecimal;
import java.time.LocalDate;
public record RegionEmployeeResponse(BigDecimal employeeId, String firstName, String lastName, String email, String phoneNumber, LocalDate hireDate, BigDecimal salary, String jobTitle, BigDecimal departmentId, String departmentName, BigDecimal locationId, String city, String countryName) {
    public String fullName() { return ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim(); }
}

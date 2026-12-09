package com.hr.frontend.dto.member2;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
public class EmployeeForm {
    @Positive @Digits(integer = 6, fraction = 0)
    private BigDecimal employeeId;
    @NotBlank(message = "First name is required") @Size(max = 20) @Pattern(regexp = "^[a-zA-Z ]+$", message = "First name must contain only letters")
    private String firstName;
    @NotBlank @Size(max = 25) @Pattern(regexp = "^[a-zA-Z ]+$", message = "Last name must contain only letters")
    private String lastName;
    @NotBlank @Size(max = 25) @Email(message = "Enter a valid email address") @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$", message = "Email must end with @gmail.com")
    private String email;
    @NotBlank(message = "Mobile number is required") @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must contain exactly 10 digits")
    private String phoneNumber;
    @NotNull @PastOrPresent @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hireDate;
    @NotBlank @Size(max = 10)
    private String jobId;
    @Positive @Digits(integer = 6, fraction = 2)
    private BigDecimal salary;
    @DecimalMin("0.00") @DecimalMax("0.99") @Digits(integer = 0, fraction = 2)
    private BigDecimal commissionPct;
    @Positive @Digits(integer = 6, fraction = 0)
    private BigDecimal managerId;
    @Positive @Digits(integer = 4, fraction = 0)
    private BigDecimal departmentId;

    public BigDecimal getEmployeeId() { return employeeId; }
    public void setEmployeeId(BigDecimal value) { this.employeeId = value; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String value) { this.firstName = value; }
    public String getLastName() { return lastName; }
    public void setLastName(String value) { this.lastName = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { this.email = value; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String value) { this.phoneNumber = value; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate value) { this.hireDate = value; }
    public String getJobId() { return jobId; }
    public void setJobId(String value) { this.jobId = value; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal value) { this.salary = value; }
    public BigDecimal getCommissionPct() { return commissionPct; }
    public void setCommissionPct(BigDecimal value) { this.commissionPct = value; }
    public BigDecimal getManagerId() { return managerId; }
    public void setManagerId(BigDecimal value) { this.managerId = value; }
    public BigDecimal getDepartmentId() { return departmentId; }
    public void setDepartmentId(BigDecimal value) { this.departmentId = value; }
    public EmployeeRequest toRequest(BigDecimal id) {
        return new EmployeeRequest(id, firstName, lastName, email, phoneNumber, hireDate, jobId, salary, commissionPct, managerId, departmentId);
    }
}

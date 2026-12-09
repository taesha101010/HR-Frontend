package com.hr.frontend.controller;

import com.hr.frontend.dto.member1.CreateDepartmentRequest;
import com.hr.frontend.dto.member1.UpdateDepartmentRequest;
import com.hr.frontend.dto.member1.DepartmentResponse;
import com.hr.frontend.dto.member1.DepartmentPageResponse;
import com.hr.frontend.dto.member1.DepartmentEmployeePageResponse;
import com.hr.frontend.service.DepartmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/member1/api")
public class DepartmentApiController {

    private final DepartmentService departmentService;

    public DepartmentApiController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // API 1 & 2: Paginated list and optional search
    @GetMapping("/departments")
    public DepartmentPageResponse getDepartments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String search
    ) {
        return departmentService.getDepartments(page, search);
    }

    // API 3: Get a department by ID
    @GetMapping("/departments/{departmentId}")
    public DepartmentResponse getDepartmentById(
            @PathVariable BigDecimal departmentId
    ) {
        return departmentService.getDepartmentById(departmentId);
    }

    // API 4: Create a department
    @PostMapping("/departments")
    public ResponseEntity<DepartmentResponse> createDepartment(
            @Valid @RequestBody CreateDepartmentRequest request
    ) {
        DepartmentResponse created =
                departmentService.createDepartment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    // API 5: Update a department
    @PutMapping("/departments/{departmentId}")
    public DepartmentResponse updateDepartment(
            @PathVariable BigDecimal departmentId,
            @Valid @RequestBody UpdateDepartmentRequest request
    ) {
        return departmentService.updateDepartment(departmentId, request);
    }

    // API 6: Paginated department employees
    @GetMapping("/departments/{departmentId}/employees")
    public DepartmentEmployeePageResponse getEmployeesByDepartment(
            @PathVariable BigDecimal departmentId,
            @RequestParam(defaultValue = "0") int page
    ) {
        return departmentService.getEmployeesByDepartment(
                departmentId,
                page
        );
    }

    // Handle frontend request validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException exception
    ) {
        Map<String, String> fieldErrors =
                exception.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .collect(Collectors.toMap(
                                error -> error.getField(),
                                error -> error.getDefaultMessage() == null
                                        ? "Invalid value"
                                        : error.getDefaultMessage(),
                                (first, second) -> first,
                                LinkedHashMap::new
                        ));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Please correct the highlighted fields.");
        response.put("validationErrors", fieldErrors);

        return ResponseEntity
                .badRequest()
                .body(response);
    }

    // Preserve backend HTTP status and useful error details
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Map<String, Object>> handleBackendHttpError(
            RestClientResponseException exception
    ) {
        Map<String, Object> response = new LinkedHashMap<>();

        String message = switch (exception.getStatusCode().value()) {
            case 400 -> "The submitted department information is invalid.";
            case 404 -> "The requested department or related record was not found.";
            case 409 -> "A department with the supplied details already exists.";
            default -> "The backend could not complete your request.";
        };

        response.put("message", message);
        response.put("status", exception.getStatusCode().value());

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(response);
    }

    // Handle backend connection failures
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, Object>> handleBackendUnavailable(
            RestClientException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to communicate with the HR backend. "
                                + "Please check that it is running."
                ));
    }

    // Invalid pagination or other service arguments
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidArgument(
            IllegalArgumentException exception
    ) {
        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        exception.getMessage() == null
                                ? "Invalid request."
                                : exception.getMessage()
                ));
    }
}

package com.hr.frontend.controller;

import com.hr.frontend.dto.member2.*;
import com.hr.frontend.dto.member2.LookupOptions.*;
import com.hr.frontend.service.EmployeeApiService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

@Controller
@RequestMapping("/member2")
public class EmployeePageController {
    private final EmployeeApiService api;
    public EmployeePageController(EmployeeApiService api) { this.api = api; }
    public record EmployeeRow(BigDecimal id, EmployeeListResponse employee) {}

    @GetMapping
    public String list(@RequestParam(name="page", defaultValue="0") int page,
                       @RequestParam(name="size", defaultValue="10") int size,
                       @RequestParam(name="search", defaultValue="") String search, Model model) {
        model.addAttribute("search", search);
        model.addAttribute("size", size);
        try {
            PageResponse<EmployeeListResponse> data = api.getEmployees(page, size, search);
            List<EmployeeRow> rows = data.content().stream().map(e -> new EmployeeRow(
                    EmployeeApiService.employeeId(e.employeeUrl()), e)).toList();
            model.addAttribute("data", data);
            model.addAttribute("rows", rows);
        } catch (RestClientException | IllegalStateException e) { model.addAttribute("error", message(e)); }
        return "member2/employees";
    }

    @GetMapping("/{id}/job-history")
    public String history(@PathVariable("id") BigDecimal id,
                          @RequestParam(name="page", defaultValue="0") int page,
                          @RequestParam(name="size", defaultValue="10") int size, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("size", size);
        try {
            model.addAttribute("employee", api.getEmployee(id));
            model.addAttribute("data", api.getJobHistory(id, page, size));
        } catch (RestClientException | IllegalStateException e) { model.addAttribute("error", message(e)); }
        return "member2/job-history";
    }

    @GetMapping("/add")
    public String add(@RequestParam(name="modal", defaultValue="false") boolean modal, Model model) {
        EmployeeForm form = new EmployeeForm();
        form.setHireDate(LocalDate.now());
        model.addAttribute("form", form);
        prepareForm(model, null);
        return formView(modal, false);
    }

    @PostMapping("/add")
    public String create(@Valid @ModelAttribute("form") EmployeeForm form, BindingResult errors,
                         @RequestParam(name="modal", defaultValue="false") boolean modal,
                         Model model, RedirectAttributes redirect) {
        if (form.getEmployeeId() == null && !errors.hasFieldErrors("employeeId")) {
            errors.rejectValue("employeeId", "required", "Employee ID is required for creation.");
        }
        if (!errors.hasErrors()) {
            try {
                EmployeeResponse saved = api.createEmployee(form.toRequest(form.getEmployeeId()));
                if (modal) {
                    model.addAttribute("savedMessage", "Employee added successfully.");
                    model.addAttribute("savedSearch", saved.email());
                    return "member2/employee-form :: saveResult";
                }
                redirect.addFlashAttribute("success", "Employee added successfully.");
                return "redirect:/member2";
            } catch (RestClientException | IllegalStateException e) { model.addAttribute("error", message(e)); }
        }
        prepareForm(model, null);
        return formView(modal, false);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") BigDecimal id,
                       @RequestParam(name="modal", defaultValue="false") boolean modal, Model model) {
        EmployeeForm form = new EmployeeForm();
        model.addAttribute("form", form);
        try {
            EmployeeResponse employee = api.getEmployee(id);
            form.setFirstName(employee.firstName()); form.setLastName(employee.lastName());
            form.setEmail(employee.email()); form.setPhoneNumber(employee.phoneNumber());
            form.setHireDate(employee.hireDate()); form.setSalary(employee.salary());
            form.setCommissionPct(employee.commissionPct());
            LookupOptions options = prepareForm(model, id);
            if (options != null) {
                // Display DTO has names only. Never silently guess a relationship when names collide.
                form.setJobId(unique(options.jobs(), JobOption::jobTitle, JobOption::jobId, employee.jobTitle(), ""));
                form.setDepartmentId(unique(options.departments(), DepartmentOption::departmentName,
                        DepartmentOption::departmentId, employee.departmentName(), BigDecimal.valueOf(-1)));
                form.setManagerId(unique(options.managers(), ManagerOption::fullName,
                        ManagerOption::employeeId, employee.managerName(), BigDecimal.valueOf(-1)));
                if (form.getJobId() == null || form.getJobId().isBlank() || BigDecimal.valueOf(-1).equals(form.getDepartmentId())
                        || BigDecimal.valueOf(-1).equals(form.getManagerId())) {
                    model.addAttribute("notice", "Some current relationships could not be uniquely identified. Please confirm the job, department or manager before saving.");
                }
            }
        } catch (RestClientException | IllegalStateException e) {
            model.addAttribute("error", message(e));
            model.addAttribute("editing", true); model.addAttribute("id", id);
            model.addAttribute("optionsReady", false);
        }
        return formView(modal, true);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable("id") BigDecimal id, @Valid @ModelAttribute("form") EmployeeForm form,
                         BindingResult errors, @RequestParam(name="modal", defaultValue="false") boolean modal,
                         Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                api.updateEmployee(id, form.toRequest(id));
                if (modal) {
                    model.addAttribute("savedMessage", "Employee updated successfully.");
                    return "member2/employee-form :: saveResult";
                }
                redirect.addFlashAttribute("success", "Employee updated successfully.");
                return "redirect:/member2";
            } catch (RestClientException | IllegalStateException e) { model.addAttribute("error", message(e)); }
        }
        prepareForm(model, id);
        return formView(modal, true);
    }

    // The same Thymeleaf form is reused by the popup and the non-JavaScript fallback.
    private static String formView(boolean modal, boolean editing) {
        if (modal) return "member2/employee-form :: employeeForm";
        return editing ? "member2/edit-employee" : "member2/add-employee";
    }

    private LookupOptions prepareForm(Model model, BigDecimal id) {
        model.addAttribute("editing", id != null); model.addAttribute("id", id);
        try {
            LookupOptions options = api.getOptions(id);
            model.addAttribute("options", options); model.addAttribute("optionsReady", true);
            return options;
        } catch (RestClientException | IllegalStateException e) {
            model.addAttribute("lookupError", "Cannot load jobs, departments or managers. " + message(e));
            model.addAttribute("optionsReady", false);
            return null;
        }
    }
    private static <T, V> V unique(List<T> values, Function<T,String> name, Function<T,V> id, String wanted, V unresolved) {
        if (wanted == null) return null;
        List<T> matches = values.stream().filter(v -> Objects.equals(name.apply(v), wanted)).toList();
        return matches.size() == 1 ? id.apply(matches.getFirst()) : unresolved;
    }
    private static String message(Exception e) {
        if (e instanceof RestClientResponseException response) {
            return switch (response.getStatusCode().value()) {
                case 400 -> "Invalid request. Check input values, pagination and relationships.";
                case 404 -> "Requested employee or backend endpoint was not found.";
                case 409 -> "Conflict: check duplicate employee ID, email or database constraints.";
                default -> "Backend returned HTTP " + response.getStatusCode().value() + ". Please check the backend logs.";
            };
        }
        return "Backend unavailable or response incompatible. Check BACKEND_API_URL and backend logs. For a failed save, verify whether it was applied before retrying.";
    }
}

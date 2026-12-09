package com.hr.frontend.controller;

import com.hr.frontend.service.JobsEmployeesService;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Controller
@RequestMapping("/member5")
public class JobsEmployeesController {

    private final JobsEmployeesService service;

    public JobsEmployeesController(JobsEmployeesService service) {
        this.service = service;
    }

    // Fetch jobs and employees from the backend
    private List<Map<String, Object>> jobs() {
        return service.read("/api/jobs");
    }

    private List<Map<String, Object>> employees() {
        return service.read("/api/job-management/employees");
    }

    // Convert a map value to String safely
    private String text(Map<String, Object> row, String key) {
        return Objects.toString(row.get(key), "");
    }

    // Case-insensitive keyword search
    private boolean matches(String value, String keyword) {
        return value.toLowerCase(Locale.ROOT)
                .contains(keyword.trim().toLowerCase(Locale.ROOT));
    }

    // Find a record by its ID
    private Map<String, Object> find(
            List<Map<String, Object>> rows, String key, String id) {

        return rows.stream()
                .filter(row -> text(row, key).equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Record not found"));
    }

    // Get employees assigned to a particular job
    private List<Map<String, Object>> assigned(
            List<Map<String, Object>> rows, String id) {

        return rows.stream()
                .filter(row -> id.equals(row.get("jobId")))
                .toList();
    }

    // Pagination: display 10 records per page
    private void paginate(
            Model model, List<Map<String, Object>> rows, int page) {

        int pages = Math.max(1, (rows.size() + 9) / 10);
        page = Math.max(1, Math.min(page, pages));

        int start = (page - 1) * 10;
        int end = Math.min(start + 10, rows.size());

        model.addAttribute("rows", rows.subList(start, end));
        model.addAttribute("page", page);
        model.addAttribute("pages", pages);
        model.addAttribute("start", rows.isEmpty() ? 0 : start + 1);
        model.addAttribute("end", end);
        model.addAttribute("total", rows.size());
        model.addAttribute("offset", start);
    }

    // Get the current theme from the session
    @ModelAttribute("theme")
    public String theme(HttpSession session) {
        return "light".equals(session.getAttribute("theme"))
                ? "light" : "dark";
    }

    // Screen 1: Job Management
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "jobTitle") String searchBy,
            @RequestParam(defaultValue = "jobId") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        List<Map<String, Object>> jobs = jobs();
        List<Map<String, Object>> employees = employees();
        List<Map<String, Object>> rows = new ArrayList<>();


        // Calculate assigned employee count and filter jobs by title
        for (Map<String, Object> job : jobs) {

            Map<String, Object> row = new HashMap<>(job);

            row.put("assignedCount",
                    assigned(employees, text(job, "jobId")).size());

            if (matches(text(job, "jobTitle"), keyword)) {
                rows.add(row);
            }
        }

// Sort jobs by ID, title or salary
        Comparator<Map<String, Object>> order = switch (sort) {

            case "minSalary", "maxSalary" -> Comparator.comparing(
                    row -> row.get(sort) == null
                            ? null
                            : new BigDecimal(row.get(sort).toString()),
                    Comparator.nullsLast(Comparator.naturalOrder())
            );

            default -> Comparator.comparing(
                    row -> text(row,
                            "jobTitle".equals(sort) ? "jobTitle" : "jobId"),
                    String.CASE_INSENSITIVE_ORDER
            );
        };

        rows.sort("desc".equals(direction) ? order.reversed() : order);

        model.addAttribute("masterTotal", jobs.size());
        model.addAttribute("searchBy", "jobTitle");
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);

        paginate(model, rows, page);

        return "member5/screen1";
    }

    // Screen 2: Job Details
    @GetMapping("/jobs/{id}")
    public String detail(@PathVariable String id, Model model) {

        model.addAttribute("job", find(jobs(), "jobId", id));
        model.addAttribute("count", assigned(employees(), id).size());

        return "member5/screen2";
    }

    // Screen 3: Assigned Employees
    @GetMapping("/jobs/{id}/employees")
    public String employeeList(
            @PathVariable String id,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        model.addAttribute("job", find(jobs(), "jobId", id));

        List<Map<String, Object>> all = employees();
        List<Map<String, Object>> assigned = assigned(all, id);

        // Employees available for assignment to this job
        model.addAttribute("candidates",
                all.stream()
                        .filter(employee -> !id.equals(employee.get("jobId")))
                        .toList());

        model.addAttribute("count", assigned.size());
        model.addAttribute("keyword", keyword);

        // Search employees by name, email or employee ID
        List<Map<String, Object>> filteredEmployees = assigned.stream()
                .filter(employee -> matches(
                        text(employee, "firstName") + " "
                                + text(employee, "lastName") + " "
                                + text(employee, "email") + " "
                                + text(employee, "employeeId"),
                        keyword))
                .toList();

        paginate(model, filteredEmployees, page);

        return "member5/screen3";
    }

    // Screen 4: Employee Details
    @GetMapping("/jobs/{id}/employees/{employeeId}")
    public String employee(
            @PathVariable String id,
            @PathVariable String employeeId,
            Model model) {

        List<Map<String, Object>> jobs = jobs();

        Map<String, Object> employee =
                find(employees(), "employeeId", employeeId);

        // Check whether the employee belongs to the selected job
        if (!id.equals(employee.get("jobId"))) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Employee is not assigned to this job");
        }

        model.addAttribute("job", find(jobs, "jobId", id));
        model.addAttribute("employee", employee);
        model.addAttribute("allJobs", jobs);

        return "member5/screen4";
    }

    // Common method for backend write operations
    private void write(
            String path,
            Map<String, Object> body,
            boolean update,
            RedirectAttributes flash) {

        try {
            service.write(path, body, update);
            flash.addFlashAttribute("success", "Saved successfully.");

        } catch (RestClientResponseException e) {
            flash.addFlashAttribute("error", e.getResponseBodyAsString());

        } catch (RestClientException e) {
            flash.addFlashAttribute("error",
                    "Backend connection failed. Verify the result before retrying.");
        }
    }

    // Create or update a job
    @PostMapping("/save")
    public String save(
            @RequestParam String jobId,
            @RequestParam String jobTitle,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary,
            @RequestParam(defaultValue = "false") boolean update,
            @RequestParam(defaultValue = "false") boolean detail,
            RedirectAttributes flash) {

        Map<String, Object> body = new HashMap<>();

        body.put("jobId", jobId);
        body.put("jobTitle", jobTitle);
        body.put("minSalary", minSalary);
        body.put("maxSalary", maxSalary);

        String path = update ? "/api/jobs/" + jobId : "/api/jobs";

        write(path, body, update, flash);

        // Set success message based on the operation
        if (flash.getFlashAttributes().containsKey("success")) {
            flash.addFlashAttribute("success",
                    update ? "Job updated successfully."
                            : "Job created successfully.");
        }

        return detail
                ? "redirect:/member5/jobs/" + jobId
                : "redirect:/member5";
    }

    // Assign or reassign an employee to a job
    @PostMapping("/assign")
    public String assign(
            @RequestParam BigDecimal employeeId,
            @RequestParam String jobId,
            @RequestParam(required = false) BigDecimal salary,
            @RequestParam String sourceJob,
            @RequestParam(defaultValue = "false") boolean detail,
            RedirectAttributes flash) {

        Map<String, Object> body = new HashMap<>();

        body.put("employeeId", employeeId);
        body.put("jobId", jobId);
        body.put("salary", salary);

        write("/api/job-management/assign-job", body, false, flash);

        // Return to the original job if the assignment fails
        String target = flash.getFlashAttributes().containsKey("error")
                ? sourceJob : jobId;

        return "redirect:/member5/jobs/" + target + "/employees"
                + (detail ? "/" + employeeId.toPlainString() : "");
    }

    // Switch between dark and light themes
    @PostMapping("/theme")
    public String toggle(HttpSession session) {

        session.setAttribute("theme",
                "light".equals(theme(session)) ? "dark" : "light");

        return "redirect:/member5";
    }

    // Handle backend connection and API errors
    @ExceptionHandler(RestClientException.class)
    public String unavailable(Model model) {

        model.addAttribute("error",
                "Cannot load backend data. Check HR-Backend and BACKEND_API_URL.");

        return "member5/unavailable";
    }
}

package com.hr.frontend.controller;

import com.hr.frontend.dto.member3.EmployeeManagerErrorResponse;
import com.hr.frontend.dto.member3.EmployeeManagerPageResponse;
import com.hr.frontend.service.EmployeeManagerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/member3")
public class EmployeeManagerPageController {
    private final EmployeeManagerService service;
    public EmployeeManagerPageController(EmployeeManagerService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size,
                       @RequestParam(defaultValue="") String search, Model model) {
        page = Math.max(0, page);
        size = Math.max(1, Math.min(100, size));
        search = search.trim();
        model.addAttribute("search", search);
        model.addAttribute("size", size);
        try {
            EmployeeManagerPageResponse data;
            if (search.isEmpty()) {
                data = service.getPage(page, size);
                if (page > 0 && page >= data.totalPages()) data = service.getPage(Math.max(0, data.totalPages()-1), size);
            } else {
                String term = search.toLowerCase(Locale.ROOT);
                var matches = service.getAllEmployees().stream().filter(e ->
                        contains(e.employeeName(), term) || contains(e.email(), term)).toList();
                int pages = (int)Math.ceil((double)matches.size()/size);
                page = Math.min(page, Math.max(0, pages-1));
                int start = page*size;
                data = new EmployeeManagerPageResponse(matches.subList(start, Math.min(start+size, matches.size())), page, size, matches.size(), pages, page==0, page>=pages-1);
            }
            model.addAttribute("data", data);
        } catch (RestClientException e) { model.addAttribute("error", "Unable to load employees. Check backend connection."); }
        return "member3/screen1";
    }
    private boolean contains(String value, String term) { return value != null && value.toLowerCase(Locale.ROOT).contains(term); }

    @GetMapping("/{id}")
    public String details(@PathVariable BigDecimal id, Model model, RedirectAttributes flash) {
        try {
            var employee = service.getEmployee(id);
            var reports = service.getReports(id);
            model.addAttribute("employee", employee);
            model.addAttribute("reports", reports);
            if (reports.isEmpty()) model.addAttribute("manager", service.getManager(id));
            return "member3/screen2";
        } catch (RestClientException | NoSuchElementException e) {
            flash.addFlashAttribute("error", "Unable to load employee details."); return "redirect:/member3";
        }
    }
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable BigDecimal id, Model model, RedirectAttributes flash) {
        try {
            var employee = service.getEmployee(id);
            if (employee.managerId() == null) return "redirect:/member3/" + id + "/assign";
            model.addAttribute("employee", employee);
            model.addAttribute("managers", service.getEligibleManagers(id));
            return "member3/screen3";
        } catch (RestClientException | NoSuchElementException e) {
            flash.addFlashAttribute("error", "Unable to load manager selection."); return "redirect:/member3";
        }
    }
    @PostMapping("/{id}/edit")
    public String save(@PathVariable BigDecimal id, @RequestParam(required=false) BigDecimal managerId, RedirectAttributes flash) {
        try {
            service.updateManager(id, managerId);
            flash.addFlashAttribute("success", "Reporting manager updated successfully.");
            return "redirect:/member3";
        } catch (RestClientResponseException e) {
            String message = "Manager update failed (HTTP " + e.getStatusCode().value() + ").";
            try { var body = e.getResponseBodyAs(EmployeeManagerErrorResponse.class); if (body != null && body.message() != null) message = body.message(); } catch (RuntimeException ignored) { }
            flash.addFlashAttribute("error", message);
        } catch (RestClientException e) { flash.addFlashAttribute("error", "Backend unavailable. Please try again."); }
        return "redirect:/member3/" + id + "/edit";
    }
    @GetMapping("/{id}/assign")
    public String assignPage(@PathVariable BigDecimal id, Model model, RedirectAttributes flash) {
        try {
            var employee = service.getEmployee(id);
            if (employee.managerId() != null) {
                flash.addFlashAttribute("error", "Employee already has a manager. Use Edit Manager.");
                return "redirect:/member3/" + id + "/edit";
            }
            model.addAttribute("employee", employee);
            model.addAttribute("managers", service.getEligibleManagers(id));
            return "member3/screen4";
        } catch (RestClientException | NoSuchElementException e) {
            flash.addFlashAttribute("error", "Unable to load manager selection.");
            return "redirect:/member3";
        }
    }

    @PostMapping("/{id}/assign")
    public String assign(@PathVariable BigDecimal id,
                         @RequestParam(required=false) BigDecimal managerId,
                         RedirectAttributes flash) {
        if (managerId == null) {
            flash.addFlashAttribute("error", "Please select a reporting manager.");
            return "redirect:/member3/" + id + "/assign";
        }
        try {
            service.assignManager(id, managerId);
            flash.addFlashAttribute("success", "Reporting manager assigned successfully.");
            return "redirect:/member3";
        } catch (RestClientResponseException e) {
            String message = "Manager assignment failed (HTTP " + e.getStatusCode().value() + ").";
            if (e.getStatusCode().value() == 409) {
                flash.addFlashAttribute("error", "Employee already has a manager. Use Edit Manager.");
                return "redirect:/member3/" + id + "/edit";
            }
            try {
                var body = e.getResponseBodyAs(EmployeeManagerErrorResponse.class);
                if (body != null && body.message() != null) message = body.message();
            } catch (RuntimeException ignored) { }
            flash.addFlashAttribute("error", message);
        } catch (RestClientException e) {
            flash.addFlashAttribute("error", "Backend unavailable. Please try again.");
        }
        return "redirect:/member3/" + id + "/assign";
    }
}

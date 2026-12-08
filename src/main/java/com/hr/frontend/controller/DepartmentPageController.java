package com.hr.frontend.controller;

import com.hr.frontend.dto.member1.DepartmentResponse;
import com.hr.frontend.service.DepartmentService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/member1")
public class DepartmentPageController {

    private final DepartmentService departmentService;

    public DepartmentPageController(
            DepartmentService departmentService
    ) {
        this.departmentService = departmentService;
    }

    // SCREEN 1: Department Directory
    @GetMapping
    public String showDepartments(Model model) {

        model.addAttribute("pageTitle", "Department Directory");

        return "member1/screen1";
    }

    // SCREEN 2: Add Department
    @GetMapping("/add")
    public String showAddDepartment(Model model) {

        model.addAttribute("pageTitle", "Add Department");

        return "member1/screen2";
    }

    // SCREEN 3: Update Department
    @GetMapping("/{departmentId}/edit")
    public String showUpdateDepartment(
            @PathVariable BigDecimal departmentId,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        try {
            DepartmentResponse department =
                    departmentService.getDepartmentById(
                            departmentId
                    );

            if (department == null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Department details could not be loaded."
                );

                return "redirect:/member1";
            }

            model.addAttribute("pageTitle", "Update Department");
            model.addAttribute("department", department);

            return "member1/screen3";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to load the selected department. "
                            + "Please try again."
            );

            return "redirect:/member1";
        }
    }

    // SCREEN 4: Employees belonging to a department
    @GetMapping("/{departmentId}/employees")
    public String showDepartmentEmployees(
            @PathVariable BigDecimal departmentId,
            Model model,
            RedirectAttributes redirectAttributes
    ) {

        try {
            DepartmentResponse department =
                    departmentService.getDepartmentById(
                            departmentId
                    );

            if (department == null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Department details could not be loaded."
                );

                return "redirect:/member1";
            }

            model.addAttribute(
                    "pageTitle",
                    "Department Employees"
            );

            model.addAttribute(
                    "department",
                    department
            );

            return "member1/screen4";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to load employees for the selected "
                            + "department. Please try again."
            );

            return "redirect:/member1";
        }
    }
}

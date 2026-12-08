"use strict";

/*
 * HR Management — Department Module
 *
 * Screen 1: Department directory, search and pagination
 * Screen 2: Create department
 * Screen 3: Update department
 * Screen 4: Department employees and pagination
 *
 * Browser -> Frontend API -> RestClient -> Backend -> MySQL
 */

document.addEventListener("DOMContentLoaded", () => {

    const API_BASE = "/member1/api/departments";
    const PAGE_BASE = "/member1";
    const PAGE_SIZE = 5;

    const currentScreen = document.body.dataset.member1Page;

    // ---------------------------------------------
    // COMMON UTILITIES
    // ---------------------------------------------

    function getElement(id) {
        return document.getElementById(id);
    }

    function setText(id, value) {
        const element = getElement(id);

        if (element) {
            element.textContent = value ?? "—";
        }
    }

    function showAlert(message, type = "error") {
        const alert = getElement("departmentAlert");

        if (!alert) {
            return;
        }

        alert.textContent = message;
        alert.className = "department-alert";

        alert.classList.add(
            type === "success"
                ? "department-alert-success"
                : "department-alert-error"
        );

        alert.hidden = false;
    }

    function hideAlert() {
        const alert = getElement("departmentAlert");

        if (alert) {
            alert.hidden = true;
            alert.textContent = "";
        }
    }

    function setButtonLoading(buttonId, spinnerId, loading) {
        const button = getElement(buttonId);
        const spinner = getElement(spinnerId);

        if (button) {
            button.disabled = loading;
            button.classList.toggle("is-loading", loading);
        }

        if (spinner) {
            spinner.hidden = !loading;
        }
    }

    function createElement(tag, className, text) {
        const element = document.createElement(tag);

        if (className) {
            element.className = className;
        }

        if (text !== undefined && text !== null) {
            element.textContent = String(text);
        }

        return element;
    }

    function displayValue(value) {
        return value === null ||
        value === undefined ||
        String(value).trim() === ""
            ? "Not Assigned"
            : String(value);
    }

    function readOptionalNumber(id) {
        const element = getElement(id);

        if (!element) {
            return null;
        }

        const value = element.value.trim();

        return value === "" ? null : Number(value);
    }

    function redirectToDirectory(message) {
        if (message) {
            sessionStorage.setItem(
                "departmentSuccessMessage",
                message
            );
        }

        window.location.assign(PAGE_BASE);
    }

    function showStoredSuccess() {
        const message = sessionStorage.getItem(
            "departmentSuccessMessage"
        );

        if (message) {
            sessionStorage.removeItem(
                "departmentSuccessMessage"
            );

            showAlert(message, "success");
        }
    }

    // ---------------------------------------------
    // HTTP REQUEST HELPER
    // ---------------------------------------------

    async function apiRequest(
        url,
        options = {}
    ) {
        let response;

        try {
            response = await fetch(url, {
                ...options,
                headers: {
                    "Accept": "application/json",
                    ...(options.body
                        ? {"Content-Type": "application/json"}
                        : {}),
                    ...(options.headers || {})
                }
            });

        } catch (error) {
            if (error.name === "AbortError") {
                throw error;
            }

            throw new Error(
                "Unable to connect to the frontend server. " +
                "Please check your connection."
            );
        }

        const contentType =
            response.headers.get("content-type") || "";

        let data = null;

        if (contentType.includes("application/json")) {
            try {
                data = await response.json();
            } catch {
                data = null;
            }
        }

        if (!response.ok) {

            const error = new Error(
                data?.message ||
                `Request failed with HTTP ${response.status}.`
            );

            error.status = response.status;
            error.validationErrors =
                data?.validationErrors || {};

            throw error;
        }

        if (!contentType.includes("application/json")) {
            throw new Error(
                "The server returned an unexpected response."
            );
        }

        if (data === null) {
            throw new Error(
                "The server returned an empty response."
            );
        }

        return data;
    }

    // ---------------------------------------------
    // TABLE HELPERS
    // ---------------------------------------------

    function showTableLoading(tbodyId, columns, message) {
        const tbody = getElement(tbodyId);

        if (!tbody) {
            return;
        }

        tbody.replaceChildren();

        const row = document.createElement("tr");
        const cell = document.createElement("td");

        cell.colSpan = columns;
        cell.className = "department-loading-cell";

        const container = createElement(
            "div",
            "department-loading"
        );

        container.setAttribute("role", "status");

        const spinner = createElement(
            "span",
            "department-spinner"
        );

        spinner.setAttribute("aria-hidden", "true");

        container.append(
            spinner,
            createElement("span", "", message)
        );

        cell.appendChild(container);
        row.appendChild(cell);
        tbody.appendChild(row);
    }

    function showEmptyRow(tbodyId, columns, message) {
        const tbody = getElement(tbodyId);

        if (!tbody) {
            return;
        }

        tbody.replaceChildren();

        const row = document.createElement("tr");
        const cell = createElement(
            "td",
            "department-loading-cell",
            message
        );

        cell.colSpan = columns;
        row.appendChild(cell);
        tbody.appendChild(row);
    }

    function createTableCell(content, className = "") {
        return createElement(
            "td",
            className,
            content
        );
    }

    function createActionLink(label, url, primary = false) {
        const link = createElement(
            "a",
            primary
                ? "btn btn-primary department-action-btn"
                : "btn btn-secondary department-action-btn",
            label
        );

        link.href = url;

        return link;
    }

    // ---------------------------------------------
    // PAGINATION
    // ---------------------------------------------

    function renderPagination(
        containerId,
        currentPage,
        totalPages,
        onPageChange
    ) {
        const container = getElement(containerId);

        if (!container) {
            return;
        }

        container.replaceChildren();

        if (totalPages <= 1) {
            return;
        }

        function addButton(label, page, disabled, active = false) {
            const button = createElement(
                "button",
                "department-page-button",
                label
            );

            button.type = "button";
            button.disabled = disabled;

            if (active) {
                button.classList.add("active");
                button.setAttribute("aria-current", "page");
            }

            button.setAttribute(
                "aria-label",
                typeof label === "number"
                    ? `Go to page ${label}`
                    : String(label)
            );

            button.addEventListener("click", () => {
                if (!button.disabled) {
                    onPageChange(page);
                }
            });

            container.appendChild(button);
        }

        function addEllipsis() {
            const dots = createElement(
                "span",
                "department-page-ellipsis",
                "…"
            );

            dots.setAttribute("aria-hidden", "true");
            container.appendChild(dots);
        }

        addButton(
            "Previous",
            currentPage - 1,
            currentPage === 0
        );

        const pages = new Set([
            0,
            totalPages - 1,
            currentPage - 1,
            currentPage,
            currentPage + 1
        ]);

        const visiblePages = [...pages]
            .filter(page => page >= 0 && page < totalPages)
            .sort((a, b) => a - b);

        let previousPage = -1;

        visiblePages.forEach(page => {

            if (page - previousPage > 1) {
                addEllipsis();
            }

            addButton(
                page + 1,
                page,
                false,
                page === currentPage
            );

            previousPage = page;
        });

        addButton(
            "Next",
            currentPage + 1,
            currentPage >= totalPages - 1
        );
    }

    function updateResultsInfo(
        id,
        page,
        total
    ) {
        if (total === 0) {
            setText(id, "No records found");
            return;
        }

        const start = page * PAGE_SIZE + 1;

        const end = Math.min(
            (page + 1) * PAGE_SIZE,
            total
        );

        setText(
            id,
            `Showing ${start}–${end} of ${total} records`
        );
    }

    // ---------------------------------------------
    // SCREEN 1 — DEPARTMENT DIRECTORY
    // ---------------------------------------------

    function initializeDepartmentDirectory() {

        let currentPage = 0;
        let currentSearch = "";
        let searchTimeout = null;
        let requestController = null;

        const searchInput = getElement("departmentSearch");
        const clearButton = getElement("departmentClearSearch");
        const resetButton = getElement("departmentResetSearch");

        async function loadDepartmentTotal() {
            try {
                const data = await apiRequest(
                    `${API_BASE}?page=0`
                );

                setText(
                    "departmentTotal",
                    data.totalElements
                );
            } catch {
                setText("departmentTotal", "—");
            }
        }

        async function loadDepartments(page = 0) {

            if (requestController) {
                requestController.abort();
            }

            requestController = new AbortController();

            const controller = requestController;

            const params = new URLSearchParams();
            params.set("page", String(page));

            if (currentSearch) {
                params.set("search", currentSearch);
            }

            hideAlert();

            showTableLoading(
                "departmentTableBody",
                4,
                "Loading departments..."
            );

            const emptyState = getElement(
                "departmentEmptyState"
            );

            if (emptyState) {
                emptyState.hidden = true;
            }

            try {
                const data = await apiRequest(
                    `${API_BASE}?${params.toString()}`,
                    {signal: controller.signal}
                );

                if (controller !== requestController) {
                    return;
                }

                currentPage = data.currentPage;

                setText(
                    "departmentMatches",
                    data.totalElements
                );

                setText(
                    "departmentPageSize",
                    data.pageSize
                );

                renderDepartmentRows(data.content || []);

                updateResultsInfo(
                    "departmentResultsInfo",
                    data.currentPage,
                    data.totalElements
                );

                renderPagination(
                    "departmentPagination",
                    data.currentPage,
                    data.totalPages,
                    loadDepartments
                );

            } catch (error) {

                if (error.name === "AbortError") {
                    return;
                }

                if (controller !== requestController) {
                    return;
                }

                showAlert(error.message);

                showEmptyRow(
                    "departmentTableBody",
                    4,
                    "Unable to load departments."
                );

                setText(
                    "departmentResultsInfo",
                    "Departments unavailable"
                );

                getElement("departmentPagination")
                    ?.replaceChildren();
            }
        }

        function renderDepartmentRows(departments) {

            const tbody = getElement(
                "departmentTableBody"
            );

            if (!tbody) {
                return;
            }

            tbody.replaceChildren();

            const emptyState = getElement(
                "departmentEmptyState"
            );

            if (departments.length === 0) {

                if (emptyState) {
                    emptyState.hidden = false;
                }

                return;
            }

            if (emptyState) {
                emptyState.hidden = true;
            }

            departments.forEach(department => {

                const row = document.createElement("tr");

                const nameCell = createTableCell(
                    department.departmentName,
                    "department-name-cell"
                );

                const managerCell = createTableCell(
                    displayValue(department.managerName)
                );

                const locationCell = createTableCell(
                    displayValue(department.locationName)
                );

                const actionCell = createTableCell(
                    "",
                    "department-actions-cell"
                );

                const actions = createElement(
                    "div",
                    "department-row-actions"
                );

                const id = encodeURIComponent(
                    String(department.departmentId)
                );

                actions.append(
                    createActionLink(
                        "Update",
                        `${PAGE_BASE}/${id}/edit`
                    ),
                    createActionLink(
                        "View Employees",
                        `${PAGE_BASE}/${id}/employees`,
                        true
                    )
                );

                actionCell.appendChild(actions);

                row.append(
                    nameCell,
                    managerCell,
                    locationCell,
                    actionCell
                );

                tbody.appendChild(row);
            });
        }

        function clearSearch() {
            if (!searchInput) {
                return;
            }

            clearTimeout(searchTimeout);

            searchInput.value = "";
            currentSearch = "";

            if (clearButton) {
                clearButton.hidden = true;
            }

            loadDepartments(0);
        }

        if (searchInput) {

            searchInput.addEventListener(
                "input",
                () => {

                    clearTimeout(searchTimeout);

                    currentSearch =
                        searchInput.value.trim();

                    if (clearButton) {
                        clearButton.hidden =
                            currentSearch.length === 0;
                    }

                    searchTimeout = setTimeout(
                        () => loadDepartments(0),
                        300
                    );
                }
            );
        }

        clearButton?.addEventListener(
            "click",
            clearSearch
        );

        resetButton?.addEventListener(
            "click",
            clearSearch
        );

        showStoredSuccess();

        loadDepartmentTotal();
        loadDepartments(0);
    }

    // ---------------------------------------------
    // FORM VALIDATION
    // ---------------------------------------------

    function clearFieldErrors() {

        document.querySelectorAll(
            ".department-field-error"
        ).forEach(element => {
            element.textContent = "";
            element.hidden = true;
        });

        document.querySelectorAll(
            ".form-control"
        ).forEach(element => {
            element.classList.remove("is-invalid");
            element.removeAttribute("aria-invalid");
        });
    }

    function showFieldErrors(errors = {}) {

        Object.entries(errors).forEach(
            ([field, message]) => {

                const input = getElement(field);
                const error = getElement(`${field}Error`);

                if (input) {
                    input.classList.add("is-invalid");
                    input.setAttribute(
                        "aria-invalid",
                        "true"
                    );
                }

                if (error) {
                    error.textContent = message;
                    error.hidden = false;
                }
            }
        );
    }

    function isValidForm(form) {
        if (!form.checkValidity()) {
            form.reportValidity();
            return false;
        }

        return true;
    }

    // ---------------------------------------------
    // SCREEN 2 — CREATE DEPARTMENT
    // ---------------------------------------------

    function initializeCreateDepartment() {

        const form = getElement(
            "departmentCreateForm"
        );

        if (!form) {
            return;
        }

        form.addEventListener("reset", () => {
            clearFieldErrors();
            hideAlert();
        });

        form.addEventListener(
            "submit",
            async event => {

                event.preventDefault();

                clearFieldErrors();
                hideAlert();

                if (!isValidForm(form)) {
                    return;
                }

                const request = {
                    departmentId:
                        Number(getElement("departmentId").value),

                    departmentName:
                        getElement("departmentName").value.trim(),

                    managerId:
                        readOptionalNumber("managerId"),

                    locationId:
                        readOptionalNumber("locationId")
                };

                setButtonLoading(
                    "departmentCreateButton",
                    "departmentCreateSpinner",
                    true
                );

                try {
                    const created = await apiRequest(
                        API_BASE,
                        {
                            method: "POST",
                            body: JSON.stringify(request)
                        }
                    );

                    redirectToDirectory(
                        `Department "${created.departmentName}" ` +
                        "was created successfully."
                    );

                } catch (error) {

                    showAlert(error.message);

                    showFieldErrors(
                        error.validationErrors
                    );

                } finally {

                    setButtonLoading(
                        "departmentCreateButton",
                        "departmentCreateSpinner",
                        false
                    );
                }
            }
        );
    }

    // ---------------------------------------------
    // SCREEN 3 — UPDATE DEPARTMENT
    // ---------------------------------------------

    function initializeUpdateDepartment() {

        const form = getElement(
            "departmentUpdateForm"
        );

        if (!form) {
            return;
        }

        const departmentId =
            document.body.dataset.departmentId ||
            form.dataset.departmentId;

        const hasManager =
            document.body.dataset.hasManager === "true";

        const hasLocation =
            document.body.dataset.hasLocation === "true";

        // Current backend GET response contains managerName
        // and locationName, but not managerId/locationId.
        //
        // PUT with null IDs clears relationships.
        //
        // Protect departments with existing assignments.

        const assignmentsPresent =
            hasManager || hasLocation;

        const submitButton = getElement(
            "departmentUpdateButton"
        );

        if (assignmentsPresent && submitButton) {
            submitButton.disabled = true;
        }

        form.addEventListener(
            "submit",
            async event => {

                event.preventDefault();

                clearFieldErrors();
                hideAlert();

                if (assignmentsPresent) {
                    showAlert(
                        "This department has existing manager " +
                        "or location assignments. Editing is " +
                        "temporarily unavailable to protect " +
                        "those relationships."
                    );

                    return;
                }

                if (!departmentId) {
                    showAlert(
                        "Department ID is missing."
                    );
                    return;
                }

                if (!isValidForm(form)) {
                    return;
                }

                const request = {
                    departmentName:
                        getElement("departmentName").value.trim(),

                    managerId: null,
                    locationId: null
                };

                setButtonLoading(
                    "departmentUpdateButton",
                    "departmentUpdateSpinner",
                    true
                );

                try {

                    const updated = await apiRequest(
                        `${API_BASE}/${encodeURIComponent(departmentId)}`,
                        {
                            method: "PUT",
                            body: JSON.stringify(request)
                        }
                    );

                    redirectToDirectory(
                        `Department "${updated.departmentName}" ` +
                        "was updated successfully."
                    );

                } catch (error) {

                    showAlert(error.message);

                    showFieldErrors(
                        error.validationErrors
                    );

                } finally {

                    setButtonLoading(
                        "departmentUpdateButton",
                        "departmentUpdateSpinner",
                        false
                    );
                }
            }
        );
    }

    // ---------------------------------------------
    // SCREEN 4 — DEPARTMENT EMPLOYEES
    // ---------------------------------------------

    function initializeDepartmentEmployees() {

        const departmentId =
            document.body.dataset.departmentId;

        if (!departmentId) {
            showAlert("Department ID is missing.");
            return;
        }

        let currentPage = 0;
        let requestController = null;

        async function loadEmployees(page = 0) {

            if (requestController) {
                requestController.abort();
            }

            requestController = new AbortController();

            const controller = requestController;

            hideAlert();

            showTableLoading(
                "departmentEmployeeTableBody",
                3,
                "Loading employee records..."
            );

            const emptyState = getElement(
                "departmentEmployeeEmptyState"
            );

            if (emptyState) {
                emptyState.hidden = true;
            }

            try {

                const url =
                    `${API_BASE}/` +
                    `${encodeURIComponent(departmentId)}/employees` +
                    `?page=${page}`;

                const data = await apiRequest(
                    url,
                    {signal: controller.signal}
                );

                if (controller !== requestController) {
                    return;
                }

                currentPage = data.currentPage;

                setText(
                    "departmentEmployeeTotal",
                    data.totalElements
                );

                setText(
                    "departmentEmployeePageSize",
                    data.pageSize
                );

                renderEmployeeRows(
                    data.content || []
                );

                updateResultsInfo(
                    "departmentEmployeeResultsInfo",
                    currentPage,
                    data.totalElements
                );

                renderPagination(
                    "departmentEmployeePagination",
                    currentPage,
                    data.totalPages,
                    loadEmployees
                );

            } catch (error) {

                if (error.name === "AbortError") {
                    return;
                }

                if (controller !== requestController) {
                    return;
                }

                showAlert(error.message);

                showEmptyRow(
                    "departmentEmployeeTableBody",
                    3,
                    "Unable to load employee records."
                );

                setText(
                    "departmentEmployeeResultsInfo",
                    "Employee records unavailable"
                );

                getElement(
                    "departmentEmployeePagination"
                )?.replaceChildren();
            }
        }

        function renderEmployeeRows(employees) {

            const tbody = getElement(
                "departmentEmployeeTableBody"
            );

            if (!tbody) {
                return;
            }

            tbody.replaceChildren();

            const emptyState = getElement(
                "departmentEmployeeEmptyState"
            );

            if (employees.length === 0) {

                if (emptyState) {
                    emptyState.hidden = false;
                }

                return;
            }

            if (emptyState) {
                emptyState.hidden = true;
            }

            employees.forEach(employee => {

                const row = document.createElement("tr");

                const nameCell = createTableCell(
                    displayValue(employee.employeeName),
                    "department-name-cell"
                );

                const emailCell = createTableCell(
                    displayValue(employee.email)
                );

                const jobCell = createTableCell(
                    displayValue(employee.jobTitle)
                );

                row.append(
                    nameCell,
                    emailCell,
                    jobCell
                );

                tbody.appendChild(row);
            });
        }

        loadEmployees(0);
    }

    // ---------------------------------------------
    // INITIALIZE THE CORRECT SCREEN
    // ---------------------------------------------

    switch (currentScreen) {

        case "departments":
            initializeDepartmentDirectory();
            break;

        case "add":
            initializeCreateDepartment();
            break;

        case "edit":
            initializeUpdateDepartment();
            break;

        case "employees":
            initializeDepartmentEmployees();
            break;

        default:
            break;
    }

});

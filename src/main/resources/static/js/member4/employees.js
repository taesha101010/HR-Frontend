
document.addEventListener('DOMContentLoaded', () => {

    const regionId =
        document.querySelector('[data-region-id]')?.dataset.regionId;

    const body = document.getElementById('employeesBody');
    const search = document.getElementById('employeeSearch');
    const country = document.getElementById('countryFilter');
    const locationSelect = document.getElementById('locationFilter');
    const pagination = document.getElementById('employeesPagination');
    const resultCount = document.getElementById('employeesResultCount');

    const employeeCountBadge =
        document.getElementById('employeeCountBadge');

    if (
        !regionId || !body || !search || !country ||
        !locationSelect || !pagination || !resultCount
    ) {
        console.error('Employee directory elements are missing.');
        return;
    }

    let rows = [];
    let filtered = [];
    let page = 1;
    const pageSize = 10;

    const esc = value =>
        String(value ?? '').replace(/[&<>"']/g, char => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        })[char]);

    const formatDate = value => {
        if (!value) return '—';

        const date = new Date(value + 'T00:00:00');

        return Number.isNaN(date.getTime())
            ? value
            : date.toLocaleDateString(undefined, {
                day: '2-digit',
                month: 'short',
                year: 'numeric'
            });
    };

    const apply = () => {

        const query = search.value.trim().toLowerCase();
        const selectedCountry = country.value.toLowerCase();
        const selectedLocation = locationSelect.value;

        filtered = rows.filter(employee => {

            const employeeName =
                `${employee.firstName || ''} ${employee.lastName || ''}`
                    .toLowerCase();

            return employeeName.includes(query)
                && (
                    !selectedCountry ||
                    (employee.countryName || '').toLowerCase() === selectedCountry
                )
                && (
                    !selectedLocation ||
                    String(employee.locationId || '') === selectedLocation
                );
        });

        const pages = Math.max(
            1,
            Math.ceil(filtered.length / pageSize)
        );

        page = Math.min(Math.max(1, page), pages);

        const start = (page - 1) * pageSize;
        const end = Math.min(start + pageSize, filtered.length);

        body.innerHTML = filtered.length
            ? filtered.slice(start, end).map(employee => `
                <tr>
                    <td>
                        <div class="m4-employee-cell">
                            <span class="m4-employee-avatar">
                                ${esc(
                (
                    (employee.firstName || 'E')[0] +
                    (employee.lastName || '')
                ).slice(0, 2).toUpperCase()
            )}
                            </span>
                            <strong>
                                ${esc(
                `${employee.firstName || ''} ${employee.lastName || ''}`
                    .trim() || 'Employee'
            )}
                            </strong>
                        </div>
                    </td>
                    <td>${esc(employee.email || '—')}</td>
                    <td>${esc(employee.phoneNumber || '—')}</td>
                    <td>${esc(employee.countryName || '—')}</td>
                    <td>${esc(employee.city || '—')}</td>
                    <td>${esc(employee.departmentName || '—')}</td>
                    <td>${esc(employee.jobTitle || '—')}</td>
                    <td>${esc(formatDate(employee.hireDate))}</td>
                </tr>
            `).join('')
            : `
                <tr>
                    <td colspan="8" class="m4-state">
                        ${rows.length
                ? 'No employees match these filters.'
                : 'No employees were returned for this region.'}
                    </td>
                </tr>
            `;

        resultCount.textContent = filtered.length
            ? `Showing ${start + 1}–${end} of ${filtered.length} employees`
            : '0 employees';

        pagination.innerHTML = '';

        if (pages > 1) {

            const addButton = (
                label,
                target,
                disabled,
                active = false
            ) => {

                const button = document.createElement('button');

                button.type = 'button';
                button.textContent = label;
                button.disabled = disabled;

                if (active) {
                    button.classList.add('active');
                    button.setAttribute('aria-current', 'page');
                }

                button.addEventListener('click', () => {

                    if (disabled) return;

                    page = target;
                    apply();
                });

                pagination.appendChild(button);
            };

            addButton('Previous', page - 1, page === 1);

            for (
                let p = Math.max(1, page - 2);
                p <= Math.min(pages, page + 2);
                p++
            ) {
                addButton(String(p), p, false, p === page);
            }

            addButton('Next', page + 1, page === pages);
        }

        if (employeeCountBadge) {
            employeeCountBadge.textContent = `${filtered.length} shown`;
        }
    };

    search.addEventListener('input', () => {
        page = 1;
        apply();
    });

    country.addEventListener('change', () => {
        page = 1;
        apply();
    });

    locationSelect.addEventListener('change', () => {
        page = 1;
        apply();
    });

    const loadEmployees = () => {

        body.innerHTML = `
            <tr>
                <td colspan="8" class="m4-state">
                    <div class="m4-loading">
                        <span class="m4-spinner"></span>
                        <span>Loading employees...</span>
                    </div>
                </td>
            </tr>
        `;

        fetch(
            `/member4/regions/${encodeURIComponent(regionId)}/employees/data`
        )
            .then(response => {

                if (!response.ok) {
                    throw new Error('Failed to load employee data.');
                }

                return response.json();
            })
            .then(data => {

                rows = Array.isArray(data.employees)
                    ? data.employees
                    : [];

                document.getElementById('directoryTitle').textContent =
                    `${data.region?.regionName || 'Region'} Employees`;

                document.getElementById('regionBreadcrumb').textContent =
                    data.region?.regionName || 'Employees';

                // Employee count comes from the employee API.
                const employeeTotal =
                    document.getElementById('employeeTotal');

                if (employeeTotal) {
                    employeeTotal.textContent =
                        data.totalEmployees ?? rows.length;
                }

                // Country count comes from region hierarchy.
                const countryTotal =
                    document.getElementById('countryTotal');

                if (countryTotal) {
                    countryTotal.textContent =
                        data.totalCountries ?? 0;
                }

                // Location count comes from region hierarchy.
                const locationTotal =
                    document.getElementById('locationTotal');

                if (locationTotal) {
                    locationTotal.textContent =
                        data.totalLocations ?? 0;
                }

                // Populate employee-based country filters.
                country.innerHTML =
                    '<option value="">All Countries</option>';

                for (const value of data.countries || []) {

                    const option = document.createElement('option');

                    option.value = value;
                    option.textContent = value;

                    country.appendChild(option);
                }

                // Populate employee-based location filters.
                locationSelect.innerHTML =
                    '<option value="">All Locations</option>';

                for (const value of data.locations || []) {

                    const option = document.createElement('option');

                    option.value = String(value.locationId);
                    option.textContent = value.label;

                    locationSelect.appendChild(option);
                }

                page = 1;
                apply();
            })
            .catch(error => {

                console.error(error);

                body.innerHTML = `
                    <tr>
                        <td colspan="8" class="m4-state m4-error-state">
                            Unable to load employees.
                            <button type="button" id="retryEmployees">
                                Retry
                            </button>
                        </td>
                    </tr>
                `;

                if (employeeCountBadge) {
                    employeeCountBadge.textContent = 'Unavailable';
                }

                document.getElementById('retryEmployees')
                    ?.addEventListener('click', loadEmployees);
            });
    };

    loadEmployees();
});

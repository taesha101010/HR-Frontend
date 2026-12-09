document.addEventListener('DOMContentLoaded', () => {

    const body = document.getElementById('regionsBody');
    const search = document.getElementById('regionSearch');
    const regionFilter = document.getElementById('regionFilter');
    const pagination = document.getElementById('regionsPagination');
    const resultCount = document.getElementById('regionsResultCount');
    const countBadge = document.getElementById('regionCount');

    if (!body || !search || !regionFilter || !pagination ||
        !resultCount || !countBadge) {
        return;
    }

    let rows = [];
    let filtered = [];
    let page = 1;
    const pageSize = 5;

    const esc = value =>
        String(value ?? '').replace(/[&<>"']/g, c => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        })[c]);

    const render = () => {

        const q = search.value.trim().toLowerCase();
        const selected = regionFilter.value;

        // Apply search and region dropdown filter together.
        filtered = rows.filter(r =>
            String(r.regionName ?? '').toLowerCase().includes(q) &&
            (!selected || String(r.regionId) === selected)
        );

        const pages = Math.max(
            1,
            Math.ceil(filtered.length / pageSize)
        );

        // Keep the current page within the valid range.
        page = Math.min(Math.max(1, page), pages);

        const start = (page - 1) * pageSize;
        const end = Math.min(start + pageSize, filtered.length);

        // Render current page only.
        body.innerHTML = filtered.length
            ? filtered.slice(start, end).map(r => `
                <tr>
                    <td>
                        <div class="m4-region-cell">
                            <span class="m4-region-avatar">
                                ${esc((r.regionName || 'R').slice(0, 1).toUpperCase())}
                            </span>
                            <div>
                                <strong>${esc(r.regionName)}</strong>
                            </div>
                        </div>
                    </td>

                    <td>
                        <span class="m4-number-pill">
                            ${Number(r.totalCountries) || 0}
                        </span>
                    </td>

                    <td>
                        <span class="m4-number-pill">
                            ${Number(r.totalLocations) || 0}
                        </span>
                    </td>

                    <td>
                        <span class="m4-number-pill m4-number-accent">
                            ${Number(r.totalEmployees) || 0}
                        </span>
                    </td>

                    <td>
                        <div class="m4-row-actions">
                            <a class="m4-action-primary"
                               href="/member4/regions/${encodeURIComponent(r.regionId)}/employees">
                                Overview <span>→</span>
                            </a>

                            <a class="m4-action-secondary"
                               href="/member4/regions/${encodeURIComponent(r.regionId)}/edit">
                                Edit
                            </a>
                        </div>
                    </td>
                </tr>
            `).join('')
            : `
                <tr>
                    <td colspan="5" class="m4-state">
                        ${rows.length
                ? 'No regions match your search.'
                : 'No regions have been added yet.'}
                    </td>
                </tr>
            `;

        // Result information.
        resultCount.textContent = filtered.length
            ? `Showing ${start + 1}–${end} of ${filtered.length} regions`
            : '0 regions';

        // Pagination.
        pagination.innerHTML = '';

        if (pages > 1) {

            const addButton = (
                label,
                target,
                disabled = false,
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
                    render();
                });

                pagination.appendChild(button);
            };

            // Previous button.
            addButton(
                'Previous',
                page - 1,
                page === 1
            );

            // Page number buttons.
            const firstPage = Math.max(1, page - 2);
            const lastPage = Math.min(pages, page + 2);

            for (let p = firstPage; p <= lastPage; p++) {
                addButton(
                    String(p),
                    p,
                    false,
                    p === page
                );
            }

            // Next button.
            addButton(
                'Next',
                page + 1,
                page === pages
            );
        }

        // Total region badge.
        countBadge.textContent =
            `${rows.length} ${rows.length === 1 ? 'region' : 'regions'}`;
    };

    // Search resets pagination.
    search.addEventListener('input', () => {
        page = 1;
        render();
    });

    // Dropdown filter resets pagination.
    regionFilter.addEventListener('change', () => {
        page = 1;
        render();
    });

    // Load regions from backend.
    const loadRegions = () => {

        body.innerHTML = `
            <tr>
                <td colspan="5" class="m4-state">
                    <div class="m4-loading">
                        <span class="m4-spinner"></span>
                        <span>Loading regions...</span>
                    </div>
                </td>
            </tr>
        `;

        fetch('/member4/regions/data')
            .then(response => {
                if (!response.ok) {
                    throw new Error('Could not load regions');
                }

                return response.json();
            })
            .then(data => {

                rows = Array.isArray(data) ? data : [];

                // Reset dropdown options before repopulating.
                regionFilter.innerHTML =
                    '<option value="">All Regions</option>';

                for (const r of rows) {

                    const option = document.createElement('option');

                    option.value = String(r.regionId);
                    option.textContent = r.regionName;

                    regionFilter.appendChild(option);
                }

                page = 1;
                render();
            })
            .catch(() => {

                body.innerHTML = `
                    <tr>
                        <td colspan="5"
                            class="m4-state m4-error-state">
                            Unable to load regions.
                            <button type="button" id="retryRegions">
                                Retry
                            </button>
                        </td>
                    </tr>
                `;

                countBadge.textContent = 'Unavailable';
                resultCount.textContent = 'Unable to load results';

                document.getElementById('retryRegions')
                    ?.addEventListener('click', loadRegions);
            });
    };

    loadRegions();
});
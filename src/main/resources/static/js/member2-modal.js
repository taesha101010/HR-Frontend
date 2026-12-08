/* Employee forms are rendered by Thymeleaf; all HTTP calls stay on the frontend origin. */
(() => {
    'use strict';
    const dialog = document.getElementById('m2-employee-dialog');
    const body = document.getElementById('m2-dialog-body');
    const title = document.getElementById('m2-dialog-title');
    const feedback = document.getElementById('m2-feedback');
    if (!dialog || !body || !title || !feedback || typeof dialog.showModal !== 'function') return;

    let opener = null;
    let generation = 0;
    let saving = false;
    const modalUrl = (href) => {
        const url = new URL(href, window.location.href);
        if (url.origin !== window.location.origin) throw new Error('Unexpected form URL');
        url.searchParams.set('modal', 'true');
        return url;
    };
    async function html(url, options = {}) {
        const response = await fetch(url, {
            ...options, credentials: 'same-origin', cache: 'no-store',
            headers: { Accept: 'text/html', ...options.headers }
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        return new DOMParser().parseFromString(await response.text(), 'text/html');
    }
    function modalMessage(message, error = false) {
        const element = document.createElement('div');
        element.className = error ? 'alert alert-danger' : 'm2-modal-loading';
        element.setAttribute('role', error ? 'alert' : 'status');
        element.textContent = message;
        return element;
    }
    function showForm(doc) {
        const fragment = doc.querySelector('[data-m2-form-fragment]');
        if (!fragment) throw new Error('Employee form not returned');
        body.replaceChildren(document.importNode(fragment, true));
        const invalid = body.querySelector('input[aria-invalid="true"], select[aria-invalid="true"], .m2-field-error:not(:empty)');
        const focus = (invalid && (invalid.matches('input, select') ? invalid : invalid.parentElement.querySelector('input, select'))) ||
            body.querySelector('input:not([type="hidden"]), select, [data-m2-close]') || dialog.querySelector('[data-m2-close]');
        focus?.focus({ preventScroll: true });
    }
    function setSaving(value) {
        saving = value;
        dialog.setAttribute('aria-busy', String(value));
        dialog.querySelectorAll('button[type="submit"], button[data-m2-close]').forEach(button => { button.disabled = value; });
        dialog.querySelectorAll('a[data-m2-close]').forEach(link => { link.setAttribute('aria-disabled', String(value)); });
    }
    function notify(message, error = false, refreshUrl = null) {
        feedback.className = error ? 'alert alert-danger' : 'alert alert-success';
        feedback.replaceChildren(document.createTextNode(message));
        if (refreshUrl) {
            const link = document.createElement('a');
            link.className = 'btn btn-secondary';
            link.href = refreshUrl;
            link.textContent = 'Refresh employee table';
            feedback.append(document.createTextNode(' '), link);
        }
        feedback.hidden = false;
    }
    async function openForm(link) {
        if (dialog.open || saving) return;
        opener = link;
        const token = ++generation;
        title.textContent = link.dataset.m2Open === 'add' ? 'Add Employee' : 'Edit Employee';
        body.replaceChildren(modalMessage('Loading employee form…'));
        dialog.showModal();
        try {
            const doc = await html(modalUrl(link.href));
            if (dialog.open && token === generation) showForm(doc);
        } catch (_) {
            if (dialog.open && token === generation) body.replaceChildren(modalMessage('Could not load the form. Close it and try again after checking the backend connection.', true));
        }
    }
    // Keep the current page/search on edit. For a new employee, search by their unique email
    // so the new record is immediately visible even when its ID sorts to a later page.
    async function refreshAfterSave(result) {
        const url = new URL(window.location.href);
        url.hash = '';
        const newSearch = result.getAttribute('data-search');
        if (newSearch) {
            url.searchParams.set('search', newSearch.trim());
            url.searchParams.set('page', '0');
        }
        const message = result.textContent.trim() || 'Employee saved successfully.';
        const note = newSearch ? ' Showing the new employee. Use Reset to see all employees.' : ' The current search and page have been retained.';
        // Closing is safe now: the backend has acknowledged the write. Never send it twice.
        try {
            const doc = await html(url);
            const fresh = doc.getElementById('m2-list-view');
            const current = document.getElementById('m2-list-view');
            if (!fresh || !current || fresh.dataset.listReady !== 'true') throw new Error('Employee table not returned');
            current.replaceWith(document.importNode(fresh, true));
            if (newSearch) window.history.replaceState(null, '', url);
            notify(message + note);
        } catch (_) {
            notify(message + ' The employee table could not be refreshed. Refresh the table; do not submit the same record again.', true, url.href);
        } finally {
            setSaving(false);
            dialog.close();
            // The original edit link might have been replaced along with the table.
            if (opener && !opener.isConnected) document.querySelector('[data-m2-open="add"]')?.focus({ preventScroll: true });
        }
    }
    document.addEventListener('click', (event) => {
        if (!(event.target instanceof Element)) return;
        const open = event.target.closest('a[data-m2-open]');
        if (open && event.button === 0 && !event.ctrlKey && !event.metaKey && !event.shiftKey && !event.altKey) {
            event.preventDefault();
            void openForm(open);
            return;
        }
        const close = event.target.closest('[data-m2-close]');
        if (close && dialog.contains(close)) {
            event.preventDefault();
            if (!saving) dialog.close();
        }
    });
    dialog.addEventListener('cancel', event => { if (saving) event.preventDefault(); });
    dialog.addEventListener('close', () => {
        ++generation;
        body.replaceChildren();
        if (opener?.isConnected) opener.focus({ preventScroll: true });
        opener = null;
    });
    dialog.addEventListener('submit', async (event) => {
        if (!(event.target instanceof HTMLFormElement)) return;
        const form = event.target;
        event.preventDefault();
        if (saving || !form.reportValidity()) return;
        const payload = new URLSearchParams(new FormData(form));
        setSaving(true);
        body.querySelectorAll('[data-m2-request-error]').forEach(el => el.remove());
        const progress = modalMessage('Saving employee…');
        body.prepend(progress);
        try {
            const doc = await html(modalUrl(form.action), { method: 'POST', body: payload });
            const result = doc.querySelector('[data-m2-save-result]');
            if (result) {
                progress.textContent = 'Saved. Refreshing employee table…';
                await refreshAfterSave(result);
            } else {
                showForm(doc); // Server-side validation and API errors retain entered values.
            }
        } catch (_) {
            progress.remove();
            const warning = modalMessage('The save response could not be verified. Check the employee table before retrying; the backend may already have saved the record.', true);
            warning.dataset.m2RequestError = 'true';
            body.prepend(warning);
        } finally {
            setSaving(false);
        }
    });
})();

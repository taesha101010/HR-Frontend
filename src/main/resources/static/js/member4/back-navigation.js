document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.m4-page').forEach(page => {
        if (location.pathname === '/member4/regions') return;
        const crumb = page.querySelector('.m4-breadcrumb');
        if (!crumb) return;
        let link = crumb.querySelector('a[href="/member4/regions"]');
        if (!link) {
            link = document.createElement('a');
            link.href = '/member4/regions';
            link.className = 'm4-back-link';
            link.textContent = '← Back to Regions';
            crumb.appendChild(link);
        }
        if (link.dataset.m4BackBound) return;
        link.dataset.m4BackBound = 'true';
        link.addEventListener('click', event => {
            if (!document.referrer) return;
            try {
                const previous = new URL(document.referrer);
                if (previous.origin === location.origin && history.length > 1) {
                    event.preventDefault();
                    history.back();
                }
            } catch (_) { /* Keep the safe parent-page link. */ }
        });
    });
});

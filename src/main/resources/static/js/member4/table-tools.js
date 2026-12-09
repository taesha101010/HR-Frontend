
document.addEventListener('DOMContentLoaded', () => {

  // Support both text search and dropdown filters
  const controls = document.querySelectorAll(
      '[data-table-search], [data-table-filter]'
  );

  controls.forEach(control => {

    const tableId =
        control.dataset.tableSearch ||
        control.dataset.tableFilter;

    const table = document.getElementById(tableId);
    if (!table) return;

    const rows = [...table.querySelectorAll('tbody tr[data-row]')];

    const pageSize = 8;
    let page = 0;

    const pager = document.querySelector(
        `[data-pagination="${table.id}"]`
    );

    const count = document.querySelector(
        `[data-count="${table.id}"]`
    );

    function render() {

      const term = control.value.trim().toLowerCase();

      const visibleRows = rows.filter(row =>
          row.innerText.toLowerCase().includes(term)
      );

      const totalPages = Math.max(
          1,
          Math.ceil(visibleRows.length / pageSize)
      );

      page = Math.min(page, totalPages - 1);

      // Hide all rows first
      rows.forEach(row => {
        row.hidden = true;
      });

      // Display only current page rows
      visibleRows
          .slice(page * pageSize, (page + 1) * pageSize)
          .forEach(row => {
            row.hidden = false;
          });

      // Update record count
      if (count) {
        count.textContent =
            `${visibleRows.length} record(s)`;
      }

      // Update pagination
      if (pager) {

        pager.innerHTML = '';

        if (totalPages > 1) {

          const previous = document.createElement('button');
          previous.textContent = 'Previous';
          previous.disabled = page === 0;

          previous.onclick = () => {
            page--;
            render();
          };

          pager.append(previous);

          const label = document.createElement('span');
          label.textContent =
              `Page ${page + 1} of ${totalPages}`;

          pager.append(label);

          const next = document.createElement('button');
          next.textContent = 'Next';
          next.disabled = page === totalPages - 1;

          next.onclick = () => {
            page++;
            render();
          };

          pager.append(next);
        }
      }
    }

    // Reset to first page whenever filter changes
    control.addEventListener('input', () => {
      page = 0;
      render();
    });

    control.addEventListener('change', () => {
      page = 0;
      render();
    });

    render();
  });

});

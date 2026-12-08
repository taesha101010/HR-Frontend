document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('[data-table-search]').forEach(input => {
    const table = document.getElementById(input.dataset.tableSearch);
    if (!table) return;
    const rows = [...table.querySelectorAll('tbody tr[data-row]')];
    const pageSize = 8; let page = 0;
    const pager = document.querySelector(`[data-pagination="${table.id}"]`);
    const count = document.querySelector(`[data-count="${table.id}"]`);
    function render(){
      const term = input.value.trim().toLowerCase();
      const visible = rows.filter(r => r.innerText.toLowerCase().includes(term));
      const pages = Math.max(1, Math.ceil(visible.length/pageSize)); page = Math.min(page,pages-1);
      rows.forEach(r => r.hidden = true);
      visible.slice(page*pageSize,(page+1)*pageSize).forEach(r => r.hidden = false);
      if(count) count.textContent = `${visible.length} record(s)`;
      if(pager){ pager.innerHTML=''; if(pages>1){
        const prev=document.createElement('button');prev.textContent='Previous';prev.disabled=page===0;prev.onclick=()=>{page--;render()};pager.append(prev);
        const label=document.createElement('span');label.textContent=`Page ${page+1} of ${pages}`;pager.append(label);
        const next=document.createElement('button');next.textContent='Next';next.disabled=page===pages-1;next.onclick=()=>{page++;render()};pager.append(next);
      }}
    }
    input.addEventListener('input',()=>{page=0;render()}); render();
  });
});

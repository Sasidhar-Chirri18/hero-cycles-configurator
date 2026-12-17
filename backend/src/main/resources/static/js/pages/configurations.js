document.addEventListener('DOMContentLoaded', () => {
    const user = window.HC_AUTH.requireAuth(['ADMIN', 'SALESPERSON']);
    if (!user) return;

    const isAdmin = user.role === 'ADMIN';
    window.HC_LAYOUT.init(
        user,
        'configurations.html',
        isAdmin ? 'All Bicycle Configurations' : 'My Saved Configurations',
        'Historical quotes with locked component prices at the time of creation'
    );

    if (!isAdmin) {
        document.getElementById('new-config-cta').classList.remove('hidden');
    }

    const { escapeHtml, formatCurrency, formatDateTime } = window.HC_UI;
    const searchInput = document.getElementById('config-search-input');
    const tbody = document.getElementById('configurations-table-body');
    const countBadge = document.getElementById('config-count-badge');
    let timer = null;

    async function loadConfigurations() {
        const q = searchInput.value.trim();
        const url = q ? `/configurations?search=${encodeURIComponent(q)}` : '/configurations';
        tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-8 text-center text-slate-400">Loading configurations...</td></tr>';

        try {
            const configs = await window.HC_API.get(url);
            countBadge.textContent = `${configs.length} configuration${configs.length === 1 ? '' : 's'}`;

            if (configs.length === 0) {
                tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-10 text-center text-slate-400">No saved bicycle configurations found.</td></tr>';
                return;
            }

            tbody.innerHTML = configs.map(cfg => `
                <tr class="hover:bg-slate-50">
                    <td class="px-6 py-3.5 font-mono text-xs text-slate-600">${escapeHtml(cfg.configCode)}</td>
                    <td class="px-6 py-3.5">
                        <div class="font-semibold text-slate-900">${escapeHtml(cfg.configurationName)}</div>
                        ${cfg.notes ? `<div class="text-xs text-slate-500 max-w-md truncate">${escapeHtml(cfg.notes)}</div>` : ''}
                    </td>
                    <td class="px-6 py-3.5 text-slate-700">${escapeHtml(cfg.createdByFullName)}</td>
                    <td class="px-6 py-3.5 text-slate-600 tabular-nums">${cfg.itemCount} items</td>
                    <td class="px-6 py-3.5 text-right font-bold text-slate-900 tabular-nums">${formatCurrency(cfg.totalPrice)}</td>
                    <td class="px-6 py-3.5 text-xs text-slate-500">${formatDateTime(cfg.createdAt)}</td>
                    <td class="px-6 py-3.5 text-right">
                        <a href="configuration-details.html?id=${cfg.id}"
                           class="inline-flex items-center px-3 py-1.5 rounded-lg border border-slate-200 text-xs font-semibold text-[#d71920] hover:bg-red-50">
                            View Breakdown
                        </a>
                    </td>
                </tr>
            `).join('');
        } catch (err) {
            tbody.innerHTML = `<tr><td colspan="7" class="px-6 py-8 text-center text-red-600">${escapeHtml(err.message)}</td></tr>`;
        }
    }

    searchInput.addEventListener('input', () => {
        clearTimeout(timer);
        timer = setTimeout(loadConfigurations, 250);
    });

    loadConfigurations();
});

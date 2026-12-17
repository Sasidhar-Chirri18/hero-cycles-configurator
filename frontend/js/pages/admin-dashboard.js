document.addEventListener('DOMContentLoaded', async () => {
    const user = window.HC_AUTH.requireAuth(['ADMIN']);
    if (!user) return;

    window.HC_LAYOUT.init(
        user,
        'admin-dashboard.html',
        'Admin Dashboard',
        'Centralized component catalog, pricing governance, and configuration oversight'
    );

    const { escapeHtml, formatCurrency, formatDateTime, showToast } = window.HC_UI;

    try {
        const [components, configurations] = await Promise.all([
            window.HC_API.get('/components'),
            window.HC_API.get('/configurations')
        ]);

        const activeCount = components.filter(c => c.status === 'ACTIVE').length;
        const inactiveCount = components.length - activeCount;

        document.getElementById('kpi-total-components').textContent = components.length;
        document.getElementById('kpi-active-components').textContent = activeCount;
        document.getElementById('kpi-inactive-components').textContent = inactiveCount;
        document.getElementById('kpi-total-configs').textContent = configurations.length;

        // Category breakdown
        const grouped = new Map();
        for (const comp of components) {
            const key = comp.componentTypeLabel || comp.componentType;
            if (!grouped.has(key)) grouped.set(key, { active: 0, total: 0 });
            const entry = grouped.get(key);
            entry.total += 1;
            if (comp.status === 'ACTIVE') entry.active += 1;
        }

        const catContainer = document.getElementById('category-breakdown');
        if (grouped.size === 0) {
            catContainer.innerHTML = '<p class="text-sm text-slate-400">No components registered yet.</p>';
        } else {
            catContainer.innerHTML = Array.from(grouped.entries()).map(([label, counts]) => `
                <div class="p-3.5 rounded-lg border border-slate-200 bg-slate-50/70">
                    <div class="text-xs font-semibold text-slate-600 truncate">${escapeHtml(label)}</div>
                    <div class="mt-1.5 flex items-baseline gap-1.5">
                        <span class="text-xl font-bold text-slate-900 tabular-nums">${counts.active}</span>
                        <span class="text-xs text-slate-500">/ ${counts.total} active</span>
                    </div>
                </div>
            `).join('');
        }

        // Recent 5 configurations
        const tbody = document.getElementById('recent-configs-body');
        const recent = configurations.slice(0, 5);
        if (recent.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-8 text-center text-slate-400">No bicycle configurations saved yet.</td></tr>';
        } else {
            tbody.innerHTML = recent.map(cfg => `
                <tr class="hover:bg-slate-50">
                    <td class="px-6 py-3.5 font-mono text-xs text-slate-600">${escapeHtml(cfg.configCode)}</td>
                    <td class="px-6 py-3.5 font-medium text-slate-900">${escapeHtml(cfg.configurationName)}</td>
                    <td class="px-6 py-3.5 text-slate-600">${escapeHtml(cfg.createdByFullName)}</td>
                    <td class="px-6 py-3.5 text-slate-600 tabular-nums">${cfg.itemCount}</td>
                    <td class="px-6 py-3.5 text-right font-semibold text-slate-900 tabular-nums">${formatCurrency(cfg.totalPrice)}</td>
                    <td class="px-6 py-3.5 text-xs text-slate-500">${formatDateTime(cfg.createdAt)}</td>
                    <td class="px-6 py-3.5 text-right">
                        <a href="configuration-details.html?id=${cfg.id}" class="text-xs font-semibold text-[#d71920] hover:underline">
                            Breakdown &rarr;
                        </a>
                    </td>
                </tr>
            `).join('');
        }
    } catch (err) {
        showToast(err.message || 'Failed to load dashboard metrics.', 'error');
    }
});

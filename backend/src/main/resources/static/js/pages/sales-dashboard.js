document.addEventListener('DOMContentLoaded', async () => {
    const user = window.HC_AUTH.requireAuth(['SALESPERSON', 'ADMIN']);
    if (!user) return;

    window.HC_LAYOUT.init(
        user,
        'sales-dashboard.html',
        'Salesperson Dashboard',
        'Configure custom bicycles and manage customer quotes'
    );

    const { escapeHtml, formatCurrency, formatDateTime, showToast } = window.HC_UI;
    document.getElementById('sales-welcome').textContent = `Welcome, ${user.fullName}`;

    try {
        const [activeComponents, myConfigs] = await Promise.all([
            window.HC_API.get('/components?status=ACTIVE'),
            window.HC_API.get('/configurations')
        ]);

        document.getElementById('kpi-active-catalog').textContent = activeComponents.length;
        document.getElementById('kpi-my-configs').textContent = myConfigs.length;
        document.getElementById('kpi-latest-quote').textContent =
            myConfigs.length > 0 ? formatCurrency(myConfigs[0].totalPrice) : '₹0.00';

        const tbody = document.getElementById('sales-recent-body');
        const recent = myConfigs.slice(0, 6);
        if (recent.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="px-6 py-8 text-center text-slate-400">You have not saved any configurations yet. Click "Configure New Bicycle" to start.</td></tr>';
        } else {
            tbody.innerHTML = recent.map(cfg => `
                <tr class="hover:bg-slate-50">
                    <td class="px-6 py-3.5 font-mono text-xs text-slate-600">${escapeHtml(cfg.configCode)}</td>
                    <td class="px-6 py-3.5 font-medium text-slate-900">${escapeHtml(cfg.configurationName)}</td>
                    <td class="px-6 py-3.5 text-slate-600 tabular-nums">${cfg.itemCount} items</td>
                    <td class="px-6 py-3.5 text-right font-semibold text-slate-900 tabular-nums">${formatCurrency(cfg.totalPrice)}</td>
                    <td class="px-6 py-3.5 text-xs text-slate-500">${formatDateTime(cfg.createdAt)}</td>
                    <td class="px-6 py-3.5 text-right">
                        <a href="configuration-details.html?id=${cfg.id}" class="text-xs font-semibold text-[#d71920] hover:underline">
                            View Breakdown &rarr;
                        </a>
                    </td>
                </tr>
            `).join('');
        }
    } catch (err) {
        showToast(err.message || 'Unable to load dashboard data.', 'error');
    }
});

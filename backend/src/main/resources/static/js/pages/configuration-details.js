document.addEventListener('DOMContentLoaded', async () => {
    const user = window.HC_AUTH.requireAuth(['ADMIN', 'SALESPERSON']);
    if (!user) return;

    window.HC_LAYOUT.init(
        user,
        'configurations.html',
        'Configuration Details',
        'Itemized bicycle specification and point-in-time price breakdown'
    );

    const { escapeHtml, formatCurrency, formatDateTime } = window.HC_UI;
    const params = new URLSearchParams(window.location.search);
    const configId = params.get('id');
    const errorBox = document.getElementById('details-error');

    document.getElementById('print-quote-btn').addEventListener('click', () => window.print());

    if (!configId) {
        errorBox.textContent = 'No configuration ID was provided.';
        errorBox.classList.remove('hidden');
        return;
    }

    try {
        const cfg = await window.HC_API.get(`/configurations/${configId}`);

        document.getElementById('detail-code').textContent = cfg.configCode;
        document.getElementById('detail-name').textContent = cfg.configurationName;
        document.getElementById('detail-meta').textContent =
            `Configured by ${cfg.createdByFullName} (${cfg.createdByUsername}) on ${formatDateTime(cfg.createdAt)}`;

        if (cfg.notes) {
            const notesEl = document.getElementById('detail-notes');
            notesEl.textContent = `Notes: ${cfg.notes}`;
            notesEl.classList.remove('hidden');
        }

        document.getElementById('detail-total-price').textContent = formatCurrency(cfg.totalPrice);
        document.getElementById('detail-footer-total').textContent = formatCurrency(cfg.totalPrice);

        const tbody = document.getElementById('detail-items-body');
        tbody.innerHTML = cfg.items.map(item => `
            <tr class="hover:bg-slate-50">
                <td class="px-5 py-3.5 text-slate-600 font-medium">${escapeHtml(item.componentTypeLabel)}</td>
                <td class="px-5 py-3.5 font-mono text-xs text-slate-500">${escapeHtml(item.componentCode)}</td>
                <td class="px-5 py-3.5 font-semibold text-slate-900">${escapeHtml(item.componentName)}</td>
                <td class="px-5 py-3.5 text-right font-semibold text-slate-900 tabular-nums">${formatCurrency(item.unitPrice)}</td>
                <td class="px-5 py-3.5 text-right tabular-nums">
                    <span class="${item.priceChangedSinceCreation ? 'text-amber-700 font-medium' : 'text-slate-500'}">
                        ${formatCurrency(item.currentCatalogPrice)}
                    </span>
                    ${item.priceChangedSinceCreation
                        ? '<span class="block text-[10px] text-amber-700 font-semibold">Changed since quote</span>'
                        : ''}
                </td>
                <td class="px-5 py-3.5 text-right font-bold text-slate-900 tabular-nums">${formatCurrency(item.lineTotal)}</td>
            </tr>
        `).join('');
    } catch (err) {
        errorBox.textContent = err.message || 'Unable to load configuration details.';
        errorBox.classList.remove('hidden');
    }
});

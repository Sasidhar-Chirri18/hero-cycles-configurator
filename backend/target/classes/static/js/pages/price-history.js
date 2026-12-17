document.addEventListener('DOMContentLoaded', async () => {
    const user = window.HC_AUTH.requireAuth(['ADMIN']);
    if (!user) return;

    window.HC_LAYOUT.init(
        user,
        'price-history.html',
        'Component Price History',
        'Full audit trail of historical and effective component prices'
    );

    const { escapeHtml, formatCurrency, formatDateTime, showToast, setButtonLoading } = window.HC_UI;

    const selectEl = document.getElementById('history-component-select');
    const currentPriceEl = document.getElementById('history-current-price');
    const tbody = document.getElementById('price-history-body');

    const dialog = document.getElementById('history-price-dialog');
    const form = document.getElementById('history-price-form');
    const modalError = document.getElementById('history-modal-error');
    const newPriceInput = document.getElementById('history-new-price');
    const reasonInput = document.getElementById('history-change-reason');
    const submitBtn = document.getElementById('history-modal-submit');

    let components = [];
    const urlParams = new URLSearchParams(window.location.search);
    const requestedId = urlParams.get('componentId');

    async function loadComponentList() {
        components = await window.HC_API.get('/components');
        if (components.length === 0) {
            selectEl.innerHTML = '<option value="">No components found</option>';
            return;
        }

        selectEl.innerHTML = components.map(c =>
            `<option value="${c.id}">${escapeHtml(c.componentCode)} — ${escapeHtml(c.name)} (${escapeHtml(c.componentTypeLabel)})</option>`
        ).join('');

        if (requestedId && components.some(c => String(c.id) === requestedId)) {
            selectEl.value = requestedId;
        }
        await loadHistoryForSelected();
    }

    async function loadHistoryForSelected() {
        const componentId = selectEl.value;
        if (!componentId) return;

        const comp = components.find(c => String(c.id) === String(componentId));
        currentPriceEl.textContent = comp ? formatCurrency(comp.currentPrice) : '—';
        tbody.innerHTML = '<tr><td colspan="6" class="px-6 py-8 text-center text-slate-400">Loading price history...</td></tr>';

        try {
            const history = await window.HC_API.get(`/components/${componentId}/price-history`);
            if (history.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" class="px-6 py-8 text-center text-slate-400">No price history records found.</td></tr>';
                return;
            }

            tbody.innerHTML = history.map(row => `
                <tr class="${row.current ? 'bg-emerald-50/40' : 'hover:bg-slate-50'}">
                    <td class="px-6 py-3.5">
                        ${row.current
                            ? '<span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-100 text-emerald-800">Active Price</span>'
                            : '<span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-slate-100 text-slate-600">Historical</span>'}
                    </td>
                    <td class="px-6 py-3.5 text-right font-bold text-slate-900 tabular-nums">${formatCurrency(row.price)}</td>
                    <td class="px-6 py-3.5 text-xs text-slate-700">${formatDateTime(row.effectiveFrom)}</td>
                    <td class="px-6 py-3.5 text-xs ${row.current ? 'font-semibold text-emerald-700' : 'text-slate-600'}">
                        ${row.current ? 'Present (Active)' : formatDateTime(row.effectiveTo)}
                    </td>
                    <td class="px-6 py-3.5 text-slate-700">${escapeHtml(row.changedByName || row.changedByUsername)}</td>
                    <td class="px-6 py-3.5 text-slate-600">${escapeHtml(row.changeReason || '—')}</td>
                </tr>
            `).join('');
        } catch (err) {
            tbody.innerHTML = `<tr><td colspan="6" class="px-6 py-8 text-center text-red-600">${escapeHtml(err.message)}</td></tr>`;
        }
    }

    selectEl.addEventListener('change', () => {
        const nextUrl = new URL(window.location.href);
        nextUrl.searchParams.set('componentId', selectEl.value);
        window.history.replaceState({}, '', nextUrl);
        loadHistoryForSelected();
    });

    document.getElementById('open-inline-price-modal').addEventListener('click', () => {
        const comp = components.find(c => String(c.id) === String(selectEl.value));
        if (!comp) return;
        document.getElementById('history-modal-subtitle').textContent = `${comp.name} (Current: ${formatCurrency(comp.currentPrice)})`;
        newPriceInput.value = comp.currentPrice;
        reasonInput.value = '';
        modalError.classList.add('hidden');
        dialog.showModal();
    });

    document.getElementById('history-modal-cancel').addEventListener('click', () => dialog.close());

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        modalError.classList.add('hidden');
        const newPrice = Number(newPriceInput.value);
        if (!Number.isFinite(newPrice) || newPrice <= 0) {
            modalError.textContent = 'Price must be greater than ₹0.00.';
            modalError.classList.remove('hidden');
            return;
        }

        setButtonLoading(submitBtn, true, 'Saving...');
        try {
            const updated = await window.HC_API.put(`/components/${selectEl.value}/price`, {
                price: newPrice,
                changeReason: reasonInput.value.trim()
            });
            const idx = components.findIndex(c => String(c.id) === String(selectEl.value));
            if (idx >= 0) components[idx] = updated;
            dialog.close();
            showToast('Price revised and historical record archived.', 'success');
            await loadHistoryForSelected();
        } catch (err) {
            modalError.textContent = err.message || 'Unable to update price.';
            modalError.classList.remove('hidden');
        } finally {
            setButtonLoading(submitBtn, false);
        }
    });

    try {
        await loadComponentList();
    } catch (err) {
        showToast(err.message || 'Failed to load components.', 'error');
    }
});

document.addEventListener('DOMContentLoaded', () => {
    const user = window.HC_AUTH.requireAuth(['ADMIN']);
    if (!user) return;

    window.HC_LAYOUT.init(
        user,
        'components.html',
        'Component Management',
        'Manage bicycle components, active availability, and historical pricing'
    );

    const { escapeHtml, formatCurrency, formatDateTime, renderStatusBadge, showConfirm, showToast, setButtonLoading } = window.HC_UI;

    const searchInput = document.getElementById('filter-search');
    const typeSelect = document.getElementById('filter-type');
    const statusSelect = document.getElementById('filter-status');
    const tbody = document.getElementById('components-table-body');

    const priceDialog = document.getElementById('price-update-dialog');
    const priceForm = document.getElementById('price-update-form');
    const priceError = document.getElementById('price-modal-error');
    const newPriceInput = document.getElementById('new-price-input');
    const reasonInput = document.getElementById('price-reason-input');
    const priceSubmitBtn = document.getElementById('price-modal-submit');

    let selectedComponentForPrice = null;
    let componentsCache = [];
    let debounceTimer = null;

    async function loadComponents() {
        const params = new URLSearchParams();
        if (typeSelect.value) params.set('type', typeSelect.value);
        if (statusSelect.value) params.set('status', statusSelect.value);
        if (searchInput.value.trim()) params.set('search', searchInput.value.trim());

        const query = params.toString() ? `?${params.toString()}` : '';
        tbody.innerHTML = '<tr><td colspan="8" class="px-6 py-8 text-center text-slate-400">Loading components...</td></tr>';

        try {
            componentsCache = await window.HC_API.get(`/components${query}`);
            renderTable(componentsCache);
        } catch (err) {
            tbody.innerHTML = `<tr><td colspan="8" class="px-6 py-8 text-center text-red-600">${escapeHtml(err.message)}</td></tr>`;
        }
    }

    function renderTable(items) {
        if (!items || items.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="px-6 py-10 text-center text-slate-400">No components match your filter criteria.</td></tr>';
            return;
        }

        tbody.innerHTML = items.map(c => {
            const nextStatus = c.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
            const toggleLabel = c.status === 'ACTIVE' ? 'Deactivate' : 'Activate';
            const toggleClass = c.status === 'ACTIVE'
                ? 'text-amber-700 hover:text-amber-900'
                : 'text-emerald-700 hover:text-emerald-900';

            return `
                <tr class="hover:bg-slate-50">
                    <td class="px-5 py-3.5 font-mono text-xs text-slate-600">${escapeHtml(c.componentCode)}</td>
                    <td class="px-5 py-3.5">
                        <div class="font-semibold text-slate-900">${escapeHtml(c.name)}</div>
                        ${c.description ? `<div class="text-xs text-slate-500 max-w-xs truncate">${escapeHtml(c.description)}</div>` : ''}
                    </td>
                    <td class="px-5 py-3.5 text-slate-700">${escapeHtml(c.componentTypeLabel)}</td>
                    <td class="px-5 py-3.5">
                        <span class="px-2 py-0.5 rounded bg-slate-100 text-slate-700 text-xs font-mono">${escapeHtml(c.compatibilitySpec)}</span>
                    </td>
                    <td class="px-5 py-3.5 text-right font-semibold text-slate-900 tabular-nums">${formatCurrency(c.currentPrice)}</td>
                    <td class="px-5 py-3.5">${renderStatusBadge(c.status)}</td>
                    <td class="px-5 py-3.5 text-xs text-slate-500">${formatDateTime(c.updatedAt)}</td>
                    <td class="px-5 py-3.5 text-right whitespace-nowrap space-x-2.5 text-xs font-semibold">
                        <button type="button" data-action="price" data-id="${c.id}" class="text-[#d71920] hover:underline">
                            Update Price
                        </button>
                        <a href="component-form.html?id=${c.id}" class="text-slate-700 hover:underline">Edit</a>
                        <a href="price-history.html?componentId=${c.id}" class="text-blue-700 hover:underline">History</a>
                        <button type="button" data-action="toggle" data-id="${c.id}" data-next="${nextStatus}" class="${toggleClass} hover:underline">
                            ${toggleLabel}
                        </button>
                    </td>
                </tr>
            `;
        }).join('');
    }

    tbody.addEventListener('click', async (e) => {
        const btn = e.target.closest('button[data-action]');
        if (!btn) return;

        const id = Number(btn.dataset.id);
        const component = componentsCache.find(c => c.id === id);
        if (!component) return;

        if (btn.dataset.action === 'price') {
            selectedComponentForPrice = component;
            document.getElementById('price-modal-component-name').textContent = `${component.name} (${component.componentCode})`;
            document.getElementById('price-modal-current').textContent = formatCurrency(component.currentPrice);
            newPriceInput.value = component.currentPrice;
            reasonInput.value = '';
            priceError.classList.add('hidden');
            priceDialog.showModal();
        } else if (btn.dataset.action === 'toggle') {
            const nextStatus = btn.dataset.next;
            const actionWord = nextStatus === 'ACTIVE' ? 'Activate' : 'Deactivate';
            const confirmed = await showConfirm({
                title: `${actionWord} Component`,
                message: nextStatus === 'INACTIVE'
                    ? `Deactivating "${component.name}" prevents salespeople from selecting it in new bicycle configurations. Existing saved configurations remain untouched.`
                    : `Activating "${component.name}" makes it available in the bicycle configurator immediately.`,
                confirmText: actionWord,
                confirmVariant: nextStatus === 'INACTIVE' ? 'danger' : 'primary'
            });
            if (!confirmed) return;

            try {
                await window.HC_API.patch(`/components/${id}/status`, { status: nextStatus });
                showToast(`${component.name} marked as ${nextStatus}.`, 'success');
                await loadComponents();
            } catch (err) {
                showToast(err.message || 'Status update failed.', 'error');
            }
        }
    });

    const closePriceDialog = () => priceDialog.close();
    document.getElementById('price-modal-close').addEventListener('click', closePriceDialog);
    document.getElementById('price-modal-cancel').addEventListener('click', closePriceDialog);

    priceForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        if (!selectedComponentForPrice) return;
        priceError.classList.add('hidden');

        const parsedPrice = Number(newPriceInput.value);
        if (!Number.isFinite(parsedPrice) || parsedPrice <= 0) {
            priceError.textContent = 'Please enter a valid positive price greater than ₹0.00.';
            priceError.classList.remove('hidden');
            return;
        }

        setButtonLoading(priceSubmitBtn, true, 'Updating...');
        try {
            await window.HC_API.put(`/components/${selectedComponentForPrice.id}/price`, {
                price: parsedPrice,
                changeReason: reasonInput.value.trim()
            });
            closePriceDialog();
            showToast(`Price updated for ${selectedComponentForPrice.name}. Historical price preserved.`, 'success');
            await loadComponents();
        } catch (err) {
            priceError.textContent = err.message || 'Failed to update price.';
            priceError.classList.remove('hidden');
        } finally {
            setButtonLoading(priceSubmitBtn, false);
        }
    });

    searchInput.addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(loadComponents, 250);
    });
    typeSelect.addEventListener('change', loadComponents);
    statusSelect.addEventListener('change', loadComponents);

    loadComponents();
});

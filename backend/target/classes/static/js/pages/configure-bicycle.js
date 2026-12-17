document.addEventListener('DOMContentLoaded', async () => {
    const user = window.HC_AUTH.requireAuth(['SALESPERSON', 'ADMIN']);
    if (!user) return;

    window.HC_LAYOUT.init(
        user,
        'configure-bicycle.html',
        'Configure Bicycle',
        'Select compatible active components and preview live backend-calculated pricing'
    );

    const { escapeHtml, formatCurrency, showToast, setButtonLoading } = window.HC_UI;

    const CATEGORY_META = [
        { type: 'FRAME', title: 'Frame', required: true, multi: false, hint: 'Select the bicycle frame (determines brake mount compatibility).' },
        { type: 'GEAR_SET', title: 'Gear Set', required: true, multi: false, hint: 'Choose drivetrain speed and shifting kit.' },
        { type: 'TYRES', title: 'Tyres', required: true, multi: false, hint: 'Select terrain-appropriate tyre pair.' },
        { type: 'BRAKES', title: 'Brakes', required: true, multi: false, hint: 'Choose disc or rim braking assembly.' },
        { type: 'HANDLEBAR', title: 'Handlebar', required: false, multi: false, hint: 'Optional handlebar upgrade.' },
        { type: 'SEAT', title: 'Seat / Saddle', required: false, multi: false, hint: 'Optional saddle selection.' },
        { type: 'ACCESSORY', title: 'Other Accessories', required: false, multi: true, hint: 'Add one or more optional accessories.' }
    ];

    const slotsContainer = document.getElementById('component-slots-container');
    const breakdownList = document.getElementById('breakdown-items-list');
    const totalPriceEl = document.getElementById('breakdown-total-price');
    const validationBox = document.getElementById('pricing-validation-box');
    const errorBox = document.getElementById('pricing-error-box');
    const loadingDot = document.getElementById('pricing-loading-dot');
    const saveBtn = document.getElementById('save-config-btn');
    const nameInput = document.getElementById('config-name-input');
    const notesInput = document.getElementById('config-notes-input');

    // Selection state
    const singleSelections = new Map(); // componentType -> componentId
    const accessorySelections = new Set(); // Set<componentId>
    let allActiveComponents = [];
    let latestCalculation = null;

    async function loadActiveComponents() {
        try {
            allActiveComponents = await window.HC_API.get('/components?status=ACTIVE');
            renderComponentSlots();
        } catch (err) {
            slotsContainer.innerHTML = `<div class="bg-white rounded-xl border border-red-200 p-6 text-sm text-red-600">${escapeHtml(err.message)}</div>`;
        }
    }

    function renderComponentSlots() {
        slotsContainer.innerHTML = CATEGORY_META.map((cat, index) => {
            const items = allActiveComponents.filter(c => c.componentType === cat.type);
            const stepNum = index + 2;

            return `
                <section class="bg-white rounded-xl border border-slate-200 p-5 sm:p-6 shadow-sm">
                    <div class="flex flex-wrap items-center justify-between gap-2 mb-3">
                        <div>
                            <h3 class="text-base font-bold text-slate-900">
                                ${stepNum}. ${escapeHtml(cat.title)}
                                ${cat.required
                                    ? '<span class="ml-2 px-2 py-0.5 rounded-full text-[11px] font-semibold bg-red-50 text-[#d71920] border border-red-200">Required</span>'
                                    : '<span class="ml-2 px-2 py-0.5 rounded-full text-[11px] font-medium bg-slate-100 text-slate-600">Optional</span>'}
                            </h3>
                            <p class="text-xs text-slate-500 mt-0.5">${escapeHtml(cat.hint)}</p>
                        </div>
                        ${!cat.multi && !cat.required ? `
                            <button type="button" data-clear-type="${cat.type}" class="text-xs font-medium text-slate-500 hover:text-slate-800">
                                Clear Selection
                            </button>` : ''}
                    </div>

                    ${items.length === 0
                        ? '<p class="text-xs text-slate-400 italic py-2">No active components available in this category.</p>'
                        : `<div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                            ${items.map(comp => renderComponentCard(comp, cat)).join('')}
                           </div>`
                    }
                </section>
            `;
        }).join('');
    }

    function renderComponentCard(comp, cat) {
        const isSelected = cat.multi
            ? accessorySelections.has(comp.id)
            : singleSelections.get(cat.type) === comp.id;

        const borderClass = isSelected
            ? 'border-[#d71920] bg-red-50/40 ring-1 ring-[#d71920]'
            : 'border-slate-200 hover:border-slate-300 bg-white';

        return `
            <button type="button"
                data-comp-id="${comp.id}"
                data-comp-type="${cat.type}"
                data-multi="${cat.multi}"
                class="text-left p-4 rounded-xl border transition-all ${borderClass} flex flex-col justify-between gap-2">
                <div class="flex items-start justify-between gap-3">
                    <div class="min-w-0">
                        <div class="flex items-center gap-2 flex-wrap">
                            <span class="font-semibold text-sm text-slate-900">${escapeHtml(comp.name)}</span>
                            <span class="px-1.5 py-0.5 rounded bg-slate-100 text-slate-600 text-[10px] font-mono">${escapeHtml(comp.compatibilitySpec)}</span>
                        </div>
                        <p class="text-[11px] font-mono text-slate-400 mt-0.5">${escapeHtml(comp.componentCode)}</p>
                    </div>
                    <span class="font-bold text-sm text-slate-900 tabular-nums whitespace-nowrap">${formatCurrency(comp.currentPrice)}</span>
                </div>
                ${comp.description ? `<p class="text-xs text-slate-600 line-clamp-2">${escapeHtml(comp.description)}</p>` : ''}
            </button>
        `;
    }

    function getSelectedComponentIds() {
        const ids = [];
        for (const id of singleSelections.values()) {
            if (id) ids.push(id);
        }
        for (const id of accessorySelections.values()) {
            ids.push(id);
        }
        return ids;
    }

    async function recalculateFromBackend() {
        const ids = getSelectedComponentIds();
        errorBox.classList.add('hidden');

        if (ids.length === 0) {
            latestCalculation = null;
            breakdownList.innerHTML = '<p class="py-6 text-center text-xs text-slate-400">Select components on the left to calculate pricing.</p>';
            totalPriceEl.textContent = '₹0.00';
            validationBox.classList.add('hidden');
            saveBtn.disabled = true;
            return;
        }

        loadingDot.classList.remove('hidden');
        try {
            const calc = await window.HC_API.post('/pricing/calculate', { componentIds: ids });
            latestCalculation = calc;
            renderBreakdown(calc);
        } catch (err) {
            latestCalculation = null;
            errorBox.textContent = err.message || 'Pricing calculation failed.';
            errorBox.classList.remove('hidden');
            saveBtn.disabled = true;
        } finally {
            loadingDot.classList.add('hidden');
        }
    }

    function renderBreakdown(calc) {
        breakdownList.innerHTML = calc.items.map(item => `
            <div class="py-2.5 flex items-start justify-between gap-3">
                <div class="min-w-0">
                    <div class="text-xs font-semibold text-slate-500 uppercase tracking-wide">${escapeHtml(item.componentTypeLabel)}</div>
                    <div class="text-sm font-medium text-slate-900 truncate">${escapeHtml(item.componentName)}</div>
                </div>
                <div class="text-sm font-semibold text-slate-900 tabular-nums whitespace-nowrap">${formatCurrency(item.lineTotal)}</div>
            </div>
        `).join('');

        totalPriceEl.textContent = formatCurrency(calc.totalPrice);

        if (calc.validationMessages && calc.validationMessages.length > 0) {
            validationBox.innerHTML = calc.validationMessages
                .map(msg => `<div class="flex items-start gap-1.5"><span>&bull;</span><span>${escapeHtml(msg)}</span></div>`)
                .join('');
            validationBox.classList.remove('hidden');
        } else {
            validationBox.classList.add('hidden');
        }

        saveBtn.disabled = !calc.validForSave;
    }

    slotsContainer.addEventListener('click', async (e) => {
        const clearBtn = e.target.closest('button[data-clear-type]');
        if (clearBtn) {
            singleSelections.delete(clearBtn.dataset.clearType);
            renderComponentSlots();
            await recalculateFromBackend();
            return;
        }

        const cardBtn = e.target.closest('button[data-comp-id]');
        if (!cardBtn) return;

        const id = Number(cardBtn.dataset.compId);
        const type = cardBtn.dataset.compType;
        const isMulti = cardBtn.dataset.multi === 'true';

        if (isMulti) {
            if (accessorySelections.has(id)) {
                accessorySelections.delete(id);
            } else {
                accessorySelections.add(id);
            }
        } else {
            singleSelections.set(type, id);
        }

        renderComponentSlots();
        await recalculateFromBackend();
    });

    document.getElementById('reset-builder-btn').addEventListener('click', async () => {
        singleSelections.clear();
        accessorySelections.clear();
        nameInput.value = '';
        notesInput.value = '';
        renderComponentSlots();
        await recalculateFromBackend();
    });

    saveBtn.addEventListener('click', async () => {
        const configName = nameInput.value.trim();
        if (!configName) {
            showToast('Please enter a Bicycle Configuration Name before saving.', 'warning');
            nameInput.focus();
            return;
        }

        const componentIds = getSelectedComponentIds();
        if (!latestCalculation || !latestCalculation.validForSave) {
            showToast('Please complete all required compatible component selections.', 'warning');
            return;
        }

        setButtonLoading(saveBtn, true, 'Saving Configuration...');
        try {
            const saved = await window.HC_API.post('/configurations', {
                configurationName: configName,
                componentIds,
                notes: notesInput.value.trim()
            });
            showToast(`Configuration ${saved.configCode} saved!`, 'success');
            window.location.href = `configuration-details.html?id=${saved.id}`;
        } catch (err) {
            showToast(err.message || 'Could not save bicycle configuration.', 'error');
        } finally {
            setButtonLoading(saveBtn, false);
        }
    });

    await loadActiveComponents();
});

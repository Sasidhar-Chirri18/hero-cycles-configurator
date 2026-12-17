document.addEventListener('DOMContentLoaded', async () => {
    const user = window.HC_AUTH.requireAuth(['ADMIN']);
    if (!user) return;

    const params = new URLSearchParams(window.location.search);
    const editId = params.get('id');
    const isEdit = Boolean(editId);

    window.HC_LAYOUT.init(
        user,
        isEdit ? 'components.html' : 'component-form.html',
        isEdit ? 'Edit Component' : 'Add New Component',
        isEdit ? 'Update component specifications without altering historical prices' : 'Register a new bicycle component and its initial price'
    );

    const { formatCurrency, showToast, setButtonLoading } = window.HC_UI;

    const form = document.getElementById('component-form');
    const errorBanner = document.getElementById('form-error-banner');
    const codeInput = document.getElementById('component-code');
    const typeSelect = document.getElementById('component-type');
    const nameInput = document.getElementById('component-name');
    const compatSelect = document.getElementById('compatibility-spec');
    const priceInput = document.getElementById('component-price');
    const reasonInput = document.getElementById('change-reason');
    const descInput = document.getElementById('component-description');
    const saveBtn = document.getElementById('save-component-btn');

    if (isEdit) {
        document.getElementById('form-heading').textContent = 'Edit Component Details';
        document.getElementById('form-subheading').textContent = 'Modify name, category, compatibility, or description.';
        document.getElementById('initial-price-section').classList.add('hidden');
        document.getElementById('edit-price-notice').classList.remove('hidden');
        document.getElementById('edit-to-history-link').href = `price-history.html?componentId=${editId}`;
        codeInput.readOnly = true;
        codeInput.classList.add('bg-slate-100', 'text-slate-500', 'cursor-not-allowed');
        saveBtn.textContent = 'Update Component';

        try {
            const comp = await window.HC_API.get(`/components/${editId}`);
            codeInput.value = comp.componentCode;
            typeSelect.value = comp.componentType;
            nameInput.value = comp.name;
            compatSelect.value = comp.compatibilitySpec || 'UNIVERSAL';
            descInput.value = comp.description || '';
            document.getElementById('readonly-current-price').textContent = formatCurrency(comp.currentPrice);
        } catch (err) {
            errorBanner.textContent = err.message || 'Unable to load component details.';
            errorBanner.classList.remove('hidden');
            saveBtn.disabled = true;
        }
    }

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        errorBanner.classList.add('hidden');

        const name = nameInput.value.trim();
        const code = codeInput.value.trim().toUpperCase();

        if (!code || !name) {
            errorBanner.textContent = 'Component code and component name are required.';
            errorBanner.classList.remove('hidden');
            return;
        }

        if (!isEdit) {
            const price = Number(priceInput.value);
            if (!Number.isFinite(price) || price <= 0) {
                errorBanner.textContent = 'Initial price must be greater than ₹0.00.';
                errorBanner.classList.remove('hidden');
                return;
            }
        }

        setButtonLoading(saveBtn, true, isEdit ? 'Updating...' : 'Creating...');
        try {
            if (isEdit) {
                await window.HC_API.put(`/components/${editId}`, {
                    name,
                    componentType: typeSelect.value,
                    description: descInput.value.trim(),
                    compatibilitySpec: compatSelect.value
                });
                showToast('Component updated successfully.', 'success');
            } else {
                await window.HC_API.post('/components', {
                    componentCode: code,
                    name,
                    componentType: typeSelect.value,
                    description: descInput.value.trim(),
                    compatibilitySpec: compatSelect.value,
                    price: Number(priceInput.value),
                    changeReason: reasonInput.value.trim()
                });
                showToast('Component created successfully.', 'success');
            }
            window.location.href = 'components.html';
        } catch (err) {
            errorBanner.textContent = err.message || 'Failed to save component.';
            errorBanner.classList.remove('hidden');
        } finally {
            setButtonLoading(saveBtn, false);
        }
    });
});

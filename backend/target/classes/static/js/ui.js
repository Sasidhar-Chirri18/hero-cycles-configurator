// Shared UI helpers: INR currency formatting, safe HTML escaping, toasts, loading indicators, and native dialogs.
window.HC_UI = (() => {
    const inrFormatter = new Intl.NumberFormat('en-IN', {
        style: 'currency',
        currency: 'INR',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });

    function formatCurrency(amount) {
        const num = Number(amount ?? 0);
        return inrFormatter.format(Number.isFinite(num) ? num : 0);
    }

    function formatDateTime(isoString) {
        if (!isoString) return '—';
        const d = new Date(isoString);
        if (Number.isNaN(d.getTime())) return isoString;
        return d.toLocaleString('en-IN', {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    }

    function escapeHtml(value) {
        if (value === null || value === undefined) return '';
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function ensureToastContainer() {
        let container = document.getElementById('hc-toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'hc-toast-container';
            container.className = 'fixed top-4 right-4 z-50 flex flex-col gap-2 max-w-sm w-full pointer-events-none px-4 sm:px-0';
            document.body.appendChild(container);
        }
        return container;
    }

    function showToast(message, type = 'info') {
        const container = ensureToastContainer();
        const styles = {
            success: 'bg-emerald-900 text-white border-emerald-700',
            error: 'bg-red-900 text-white border-red-700',
            warning: 'bg-amber-900 text-white border-amber-700',
            info: 'bg-slate-900 text-white border-slate-700'
        };

        const toast = document.createElement('div');
        toast.className = `pointer-events-auto flex items-start justify-between gap-3 px-4 py-3 rounded-lg border shadow-lg text-sm transition-opacity duration-200 ${styles[type] || styles.info}`;
        toast.setAttribute('role', 'status');
        toast.innerHTML = `
            <span class="leading-snug">${escapeHtml(message)}</span>
            <button type="button" class="text-white/75 hover:text-white font-bold leading-none ml-2" aria-label="Close">&times;</button>
        `;

        toast.querySelector('button').addEventListener('click', () => toast.remove());
        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            setTimeout(() => toast.remove(), 220);
        }, 4200);
    }

    function showConfirm({ title, message, confirmText = 'Confirm', confirmVariant = 'danger' }) {
        return new Promise((resolve) => {
            const dialog = document.createElement('dialog');
            dialog.className = 'hc-dialog bg-white text-slate-900';
            const btnClass = confirmVariant === 'danger'
                ? 'bg-red-600 hover:bg-red-700 text-white'
                : 'bg-slate-900 hover:bg-slate-800 text-white';

            dialog.innerHTML = `
                <div class="p-6">
                    <h3 class="text-lg font-semibold text-slate-900">${escapeHtml(title)}</h3>
                    <p class="mt-2 text-sm text-slate-600 leading-relaxed">${escapeHtml(message)}</p>
                    <div class="mt-6 flex justify-end gap-3">
                        <button type="button" data-action="cancel"
                            class="px-4 py-2 text-sm font-medium rounded-lg border border-slate-300 text-slate-700 hover:bg-slate-50">
                            Cancel
                        </button>
                        <button type="button" data-action="confirm"
                            class="px-4 py-2 text-sm font-medium rounded-lg ${btnClass}">
                            ${escapeHtml(confirmText)}
                        </button>
                    </div>
                </div>
            `;

            const closeWith = (result) => {
                dialog.close();
                dialog.remove();
                resolve(result);
            };

            dialog.querySelector('[data-action="cancel"]').addEventListener('click', () => closeWith(false));
            dialog.querySelector('[data-action="confirm"]').addEventListener('click', () => closeWith(true));
            dialog.addEventListener('cancel', (e) => {
                e.preventDefault();
                closeWith(false);
            });

            document.body.appendChild(dialog);
            dialog.showModal();
        });
    }

    function setButtonLoading(button, isLoading, loadingLabel = 'Processing...') {
        if (!button) return;
        if (isLoading) {
            button.dataset.originalText = button.innerHTML;
            button.disabled = true;
            button.classList.add('opacity-75', 'cursor-not-allowed');
            button.innerHTML = `<span class="inline-flex items-center gap-2"><span class="hc-spinner"></span><span>${escapeHtml(loadingLabel)}</span></span>`;
        } else {
            button.disabled = false;
            button.classList.remove('opacity-75', 'cursor-not-allowed');
            if (button.dataset.originalText) {
                button.innerHTML = button.dataset.originalText;
            }
        }
    }

    function renderStatusBadge(status) {
        if (status === 'ACTIVE') {
            return `<span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-50 text-emerald-700 border border-emerald-200"><span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>Active</span>`;
        }
        return `<span class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-medium bg-slate-100 text-slate-600 border border-slate-200"><span class="w-1.5 h-1.5 rounded-full bg-slate-400"></span>Inactive</span>`;
    }

    return {
        formatCurrency,
        formatDateTime,
        escapeHtml,
        showToast,
        showConfirm,
        setButtonLoading,
        renderStatusBadge
    };
})();

document.addEventListener('DOMContentLoaded', () => {
    const currentUser = window.HC_AUTH.requireAuth(['ADMIN']);
    if (!currentUser) return;

    window.HC_LAYOUT.init(
        currentUser,
        'users.html',
        'User Management',
        'Create and manage Admin and Salesperson accounts'
    );

    const { escapeHtml, formatDateTime, showConfirm, showToast, setButtonLoading } = window.HC_UI;

    const tbody = document.getElementById('users-table-body');
    const dialog = document.getElementById('create-user-dialog');
    const form = document.getElementById('create-user-form');
    const modalError = document.getElementById('user-modal-error');
    const submitBtn = document.getElementById('user-modal-submit');

    let usersCache = [];

    async function loadUsers() {
        tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-8 text-center text-slate-400">Loading users...</td></tr>';
        try {
            usersCache = await window.HC_API.get('/users');
            renderUsers();
        } catch (err) {
            tbody.innerHTML = `<tr><td colspan="7" class="px-6 py-8 text-center text-red-600">${escapeHtml(err.message)}</td></tr>`;
        }
    }

    function renderUsers() {
        if (usersCache.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="px-6 py-8 text-center text-slate-400">No users found.</td></tr>';
            return;
        }

        tbody.innerHTML = usersCache.map(u => {
            const isSelf = u.username.toLowerCase() === currentUser.username.toLowerCase();
            const roleBadge = u.role === 'ADMIN'
                ? '<span class="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-red-50 text-[#d71920] border border-red-200">ADMIN</span>'
                : '<span class="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-blue-50 text-blue-700 border border-blue-200">SALESPERSON</span>';
            const statusBadge = u.active
                ? '<span class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-emerald-50 text-emerald-700 border border-emerald-200">Active</span>'
                : '<span class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-slate-100 text-slate-600 border border-slate-200">Disabled</span>';

            return `
                <tr class="hover:bg-slate-50">
                    <td class="px-6 py-3.5 font-mono text-xs font-semibold text-slate-900">
                        ${escapeHtml(u.username)} ${isSelf ? '<span class="ml-1 text-[10px] text-slate-400">(You)</span>' : ''}
                    </td>
                    <td class="px-6 py-3.5 font-medium text-slate-900">${escapeHtml(u.fullName)}</td>
                    <td class="px-6 py-3.5 text-slate-600">${escapeHtml(u.email)}</td>
                    <td class="px-6 py-3.5">${roleBadge}</td>
                    <td class="px-6 py-3.5">${statusBadge}</td>
                    <td class="px-6 py-3.5 text-xs text-slate-500">${formatDateTime(u.createdAt)}</td>
                    <td class="px-6 py-3.5 text-right">
                        ${isSelf
                            ? '<span class="text-xs text-slate-400">Current session</span>'
                            : `<button type="button" data-action="toggle-user" data-id="${u.id}" data-active="${!u.active}"
                                   class="text-xs font-semibold ${u.active ? 'text-amber-700 hover:underline' : 'text-emerald-700 hover:underline'}">
                                   ${u.active ? 'Disable' : 'Enable'}
                               </button>`}
                    </td>
                </tr>
            `;
        }).join('');
    }

    tbody.addEventListener('click', async (e) => {
        const btn = e.target.closest('button[data-action="toggle-user"]');
        if (!btn) return;

        const id = Number(btn.dataset.id);
        const nextActive = btn.dataset.active === 'true';
        const targetUser = usersCache.find(u => u.id === id);
        if (!targetUser) return;

        const actionLabel = nextActive ? 'Enable' : 'Disable';
        const confirmed = await showConfirm({
            title: `${actionLabel} User Account`,
            message: `Are you sure you want to ${actionLabel.toLowerCase()} "${targetUser.username}"?`,
            confirmText: actionLabel,
            confirmVariant: nextActive ? 'primary' : 'danger'
        });
        if (!confirmed) return;

        try {
            await window.HC_API.patch(`/users/${id}/status`, { active: nextActive });
            showToast(`User ${targetUser.username} ${nextActive ? 'enabled' : 'disabled'}.`, 'success');
            await loadUsers();
        } catch (err) {
            showToast(err.message || 'Unable to update user status.', 'error');
        }
    });

    document.getElementById('open-create-user-btn').addEventListener('click', () => {
        form.reset();
        modalError.classList.add('hidden');
        dialog.showModal();
    });
    document.getElementById('user-modal-close').addEventListener('click', () => dialog.close());
    document.getElementById('user-modal-cancel').addEventListener('click', () => dialog.close());

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        modalError.classList.add('hidden');

        const fullName = document.getElementById('new-user-fullname').value.trim();
        const username = document.getElementById('new-user-username').value.trim();
        const email = document.getElementById('new-user-email').value.trim();
        const password = document.getElementById('new-user-password').value;
        const role = document.getElementById('new-user-role').value;

        if (!fullName || username.length < 3 || !email || password.length < 6) {
            modalError.textContent = 'Please complete all fields (username >= 3 chars, password >= 6 chars).';
            modalError.classList.remove('hidden');
            return;
        }

        setButtonLoading(submitBtn, true, 'Creating...');
        try {
            const created = await window.HC_API.post('/users', {
                fullName,
                username,
                email,
                password,
                role
            });
            dialog.close();
            showToast(`Created ${created.role} user "${created.username}".`, 'success');
            await loadUsers();
        } catch (err) {
            modalError.textContent = err.message || 'Unable to create user.';
            modalError.classList.remove('hidden');
        } finally {
            setButtonLoading(submitBtn, false);
        }
    });

    loadUsers();
});

// Shared responsive corporate sidebar & topbar layout builder.
window.HC_LAYOUT = (() => {
    const ADMIN_NAV = [
        { href: 'admin-dashboard.html', label: 'Admin Dashboard', icon: 'grid' },
        { href: 'components.html', label: 'Component Catalog', icon: 'layers' },
        { href: 'component-form.html', label: 'Add Component', icon: 'plus' },
        { href: 'price-history.html', label: 'Price History', icon: 'history' },
        { href: 'configurations.html', label: 'All Configurations', icon: 'list' },
        { href: 'users.html', label: 'User Management', icon: 'users' }
    ];

    const SALES_NAV = [
        { href: 'sales-dashboard.html', label: 'Sales Dashboard', icon: 'grid' },
        { href: 'configure-bicycle.html', label: 'Configure Bicycle', icon: 'wrench' },
        { href: 'configurations.html', label: 'My Configurations', icon: 'list' }
    ];

    const ICONS = {
        grid: '<svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M3 3h7v7H3V3zm11 0h7v7h-7V3zM3 14h7v7H3v-7zm11 0h7v7h-7v-7z"/></svg>',
        layers: '<svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/></svg>',
        plus: '<svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4"/></svg>',
        history: '<svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>',
        wrench: '<svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"/><path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/></svg>',
        list: '<svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-3 7h3m-3 4h3m-6-4h.01M9 16h.01"/></svg>',
        users: '<svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="1.8" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z"/></svg>'
    };

    function init(user, activeHref, pageTitle, pageSubtitle = '') {
        const navItems = user.role === 'ADMIN' ? ADMIN_NAV : SALES_NAV;
        const { escapeHtml } = window.HC_UI;

        const sidebarSlot = document.getElementById('hc-sidebar');
        const topbarSlot = document.getElementById('hc-topbar');

        if (sidebarSlot) {
            sidebarSlot.innerHTML = `
                <div id="hc-mobile-backdrop" class="fixed inset-0 bg-slate-900/50 z-30 hidden lg:hidden"></div>
                <aside id="hc-sidebar-drawer"
                    class="fixed inset-y-0 left-0 z-40 w-64 bg-slate-900 text-slate-100 flex flex-col transform -translate-x-full lg:translate-x-0 transition-transform duration-200">
                    <div class="h-16 px-5 flex items-center gap-3 border-b border-slate-800">
                        <div class="w-9 h-9 rounded-lg bg-[#d71920] flex items-center justify-center font-bold text-white tracking-tight shadow-sm">
                            HC
                        </div>
                        <div>
                            <div class="text-sm font-bold tracking-wide text-white">HERO CYCLES</div>
                            <div class="text-[11px] text-slate-400">Pricing &amp; Configurator</div>
                        </div>
                    </div>

                    <nav class="flex-1 px-3 py-5 space-y-1 overflow-y-auto" aria-label="Main Navigation">
                        ${navItems.map(item => {
                            const isActive = item.href === activeHref;
                            const activeClasses = isActive
                                ? 'bg-[#d71920] text-white shadow-sm'
                                : 'text-slate-300 hover:bg-slate-800 hover:text-white';
                            return `
                                <a href="${item.href}"
                                   class="flex items-center gap-3 px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${activeClasses}">
                                    ${ICONS[item.icon] || ''}
                                    <span>${escapeHtml(item.label)}</span>
                                </a>
                            `;
                        }).join('')}
                    </nav>

                    <div class="p-4 border-t border-slate-800 bg-slate-950/40">
                        <div class="flex items-center gap-3">
                            <div class="w-9 h-9 rounded-full bg-slate-700 flex items-center justify-center text-xs font-semibold text-white uppercase">
                                ${escapeHtml((user.fullName || user.username).slice(0, 2))}
                            </div>
                            <div class="min-w-0 flex-1">
                                <p class="text-xs font-semibold text-white truncate">${escapeHtml(user.fullName)}</p>
                                <p class="text-[11px] text-slate-400 uppercase tracking-wider">${escapeHtml(user.role)}</p>
                            </div>
                        </div>
                        <button id="hc-logout-btn" type="button"
                            class="mt-3 w-full px-3 py-2 text-xs font-medium rounded-lg border border-slate-700 text-slate-200 hover:bg-slate-800 transition-colors">
                            Sign Out
                        </button>
                    </div>
                </aside>
            `;

            document.getElementById('hc-logout-btn').addEventListener('click', () => {
                window.HC_AUTH.logout();
            });
        }

        if (topbarSlot) {
            topbarSlot.innerHTML = `
                <header class="h-16 bg-white border-b border-slate-200 px-4 sm:px-6 lg:px-8 flex items-center justify-between sticky top-0 z-20">
                    <div class="flex items-center gap-3 min-w-0">
                        <button id="hc-menu-toggle" type="button"
                            class="lg:hidden p-2 rounded-lg text-slate-600 hover:bg-slate-100" aria-label="Open menu">
                            <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M4 6h16M4 12h16M4 18h16"/>
                            </svg>
                        </button>
                        <div class="min-w-0">
                            <h1 class="text-lg sm:text-xl font-bold text-slate-900 truncate">${escapeHtml(pageTitle)}</h1>
                            ${pageSubtitle ? `<p class="text-xs text-slate-500 truncate hidden sm:block">${escapeHtml(pageSubtitle)}</p>` : ''}
                        </div>
                    </div>
                    <div class="flex items-center gap-3">
                        <span class="hidden sm:inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold ${user.role === 'ADMIN' ? 'bg-red-50 text-[#d71920] border border-red-200' : 'bg-blue-50 text-blue-700 border border-blue-200'}">
                            ${escapeHtml(user.role)}
                        </span>
                    </div>
                </header>
            `;

            const toggleBtn = document.getElementById('hc-menu-toggle');
            const drawer = document.getElementById('hc-sidebar-drawer');
            const backdrop = document.getElementById('hc-mobile-backdrop');

            const closeMenu = () => {
                drawer?.classList.add('-translate-x-full');
                backdrop?.classList.add('hidden');
            };

            toggleBtn?.addEventListener('click', () => {
                drawer?.classList.remove('-translate-x-full');
                backdrop?.classList.remove('hidden');
            });
            backdrop?.addEventListener('click', closeMenu);
        }
    }

    return { init };
})();

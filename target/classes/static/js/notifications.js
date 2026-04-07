// ===== Notifications Module =====
const Notifications = {
    pollInterval: null,

    init() {
        this.loadCount();
        // Poll every 30 seconds
        if (this.pollInterval) clearInterval(this.pollInterval);
        this.pollInterval = setInterval(() => this.loadCount(), 30000);

        // Close dropdown when clicking outside
        document.addEventListener('click', (e) => {
            const bell = document.getElementById('notification-bell');
            const dropdown = document.getElementById('notification-dropdown');
            if (bell && !bell.contains(e.target)) {
                dropdown.classList.remove('show');
            }
        });
    },

    async loadCount() {
        try {
            const res = await API.get('/notifications/count');
            const badge = document.getElementById('notification-badge');
            if (res.count > 0) {
                badge.textContent = res.count > 99 ? '99+' : res.count;
                badge.classList.remove('hidden');
            } else {
                badge.classList.add('hidden');
            }
        } catch (e) {
            // silently fail
        }
    },

    async toggle() {
        const dropdown = document.getElementById('notification-dropdown');
        const isShowing = dropdown.classList.contains('show');
        
        if (isShowing) {
            dropdown.classList.remove('show');
        } else {
            await this.loadNotifications();
            dropdown.classList.add('show');
        }
    },

    async loadNotifications() {
        try {
            const notifications = await API.get('/notifications');
            const list = document.getElementById('notification-list');
            
            if (!notifications || notifications.length === 0) {
                list.innerHTML = '<div class="notification-empty">🔔 No notifications yet</div>';
                return;
            }

            list.innerHTML = notifications.slice(0, 20).map(n => `
                <div class="notification-item ${n.isRead ? '' : 'unread'}" 
                     onclick="Notifications.markRead(${n.id}, this)">
                    <div class="message">${escapeHtml(n.message)}</div>
                    <div class="time">${timeAgo(n.createdAt)}</div>
                </div>
            `).join('');
        } catch (e) {
            console.error('Failed to load notifications', e);
        }
    },

    async markRead(id, el) {
        try {
            await API.put(`/notifications/${id}/read`);
            if (el) el.classList.remove('unread');
            this.loadCount();
        } catch (e) {
            console.error(e);
        }
    },

    async markAllRead(e) {
        if (e) e.preventDefault();
        try {
            await API.put('/notifications/read-all');
            this.loadCount();
            this.loadNotifications();
            showToast('All notifications marked as read', 'success');
        } catch (e) {
            console.error(e);
        }
    },

    destroy() {
        if (this.pollInterval) {
            clearInterval(this.pollInterval);
            this.pollInterval = null;
        }
    }
};

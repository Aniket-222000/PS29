// ===== Reminders Module =====
const Reminders = {
    reminders: [],
    currentFilter: 'ALL',

    async render() {
        const content = document.getElementById('page-content');
        content.innerHTML = '<div class="loading-overlay"><div class="spinner"></div></div>';
        try {
            this.reminders = await API.get('/reminders');
            content.innerHTML = this.buildHTML();
        } catch (err) {
            content.innerHTML = '<div class="empty-state"><div class="icon">⚠️</div><h3>Failed to load reminders</h3></div>';
        }
    },

    buildHTML() {
        return `
            <div class="toolbar">
                <div class="toolbar-left">
                    <div class="filter-tabs">
                        <button class="filter-tab active" onclick="Reminders.filter('ALL', this)">All</button>
                        <button class="filter-tab" onclick="Reminders.filter('PENDING', this)">Pending</button>
                        <button class="filter-tab" onclick="Reminders.filter('OVERDUE', this)">Overdue</button>
                        <button class="filter-tab" onclick="Reminders.filter('DONE', this)">Done</button>
                    </div>
                </div>
                <div class="toolbar-right">
                    <button class="btn btn-primary" onclick="Reminders.openModal()">+ Add Reminder</button>
                </div>
            </div>
            <div id="reminders-list">${this.buildList(this.reminders)}</div>
        `;
    },

    buildList(reminders) {
        if (!reminders.length) {
            return '<div class="empty-state"><div class="icon">⏰</div><h3>No reminders</h3><p>Create a reminder to stay on track</p></div>';
        }
        const typeIcons = { CALL:'📞', FOLLOW_UP:'📋', MEETING:'🤝', EMAIL:'📧', OTHER:'📌' };
        const typeColors = { CALL:'rgba(59,130,246,0.15)', FOLLOW_UP:'rgba(99,102,241,0.15)', MEETING:'rgba(139,92,246,0.15)', EMAIL:'rgba(245,158,11,0.15)', OTHER:'rgba(107,107,153,0.15)' };
        const now = new Date();

        return reminders.map(r => {
            const due = new Date(r.dueDateTime);
            const isOverdue = r.status === 'PENDING' && due < now;
            const isDone = r.status === 'DONE' || r.status === 'DISMISSED';
            let cls = '';
            if (isOverdue) cls = 'overdue';
            else if (isDone) cls = 'done';
            else cls = 'upcoming';

            return `
                <div class="reminder-card ${cls}">
                    <div class="reminder-icon" style="background:${typeColors[r.type] || typeColors.OTHER};color:var(--text-primary);">
                        ${typeIcons[r.type] || '📌'}
                    </div>
                    <div class="reminder-content">
                        <div class="reminder-title">${escapeHtml(r.title)}</div>
                        <div class="reminder-meta">
                            <span>📅 ${formatDateTime(r.dueDateTime)}</span>
                            <span class="badge ${isOverdue ? 'badge-danger' : isDone ? 'badge-success' : 'badge-warning'}">${isOverdue ? 'OVERDUE' : r.status}</span>
                            ${r.contactName ? '<span>👤 ' + escapeHtml(r.contactName) + '</span>' : ''}
                            ${r.dealTitle ? '<span>💰 ' + escapeHtml(r.dealTitle) + '</span>' : ''}
                        </div>
                        ${r.description ? '<div style="font-size:0.8rem;color:var(--text-muted);margin-top:6px;">' + escapeHtml(r.description) + '</div>' : ''}
                    </div>
                    <div class="reminder-actions">
                        ${r.status === 'PENDING' ? '<button class="btn btn-sm btn-success" onclick="Reminders.markDone(' + r.id + ')" title="Mark Done">✓</button>' : ''}
                        ${r.status === 'PENDING' ? '<button class="btn btn-sm btn-secondary" onclick="Reminders.dismiss(' + r.id + ')" title="Dismiss">✕</button>' : ''}
                        <button class="btn btn-sm btn-secondary" onclick="Reminders.remove(${r.id})" title="Delete">🗑️</button>
                    </div>
                </div>
            `;
        }).join('');
    },

    filter(type, btn) {
        document.querySelectorAll('.filter-tab').forEach(t => t.classList.remove('active'));
        if (btn) btn.classList.add('active');
        this.currentFilter = type;
        const now = new Date();
        let filtered = this.reminders;
        if (type === 'PENDING') filtered = this.reminders.filter(r => r.status === 'PENDING');
        else if (type === 'OVERDUE') filtered = this.reminders.filter(r => r.status === 'PENDING' && new Date(r.dueDateTime) < now);
        else if (type === 'DONE') filtered = this.reminders.filter(r => r.status === 'DONE' || r.status === 'DISMISSED');
        document.getElementById('reminders-list').innerHTML = this.buildList(filtered);
    },

    async openModal(reminder = null) {
        try {
            const [contacts, deals] = await Promise.all([API.get('/contacts'), API.get('/deals')]);
            document.getElementById('reminder-contactId').innerHTML = '<option value="">Select Contact</option>' +
                contacts.map(c => `<option value="${c.id}">${c.firstName} ${c.lastName}</option>`).join('');
            document.getElementById('reminder-dealId').innerHTML = '<option value="">Select Deal</option>' +
                deals.map(d => `<option value="${d.id}">${d.title}</option>`).join('');
        } catch (e) { /* ignore */ }

        document.getElementById('reminder-modal-title').textContent = reminder ? 'Edit Reminder' : 'Add Reminder';
        document.getElementById('reminder-id').value = reminder ? reminder.id : '';
        document.getElementById('reminder-title').value = reminder ? reminder.title : '';
        document.getElementById('reminder-type').value = reminder ? reminder.type : 'FOLLOW_UP';
        document.getElementById('reminder-dueDateTime').value = '';
        document.getElementById('reminder-description').value = reminder ? (reminder.description || '') : '';
        if (reminder) {
            document.getElementById('reminder-contactId').value = reminder.contactId || '';
            document.getElementById('reminder-dealId').value = reminder.dealId || '';
        }
        document.getElementById('reminder-modal').classList.add('show');
    },

    closeModal() {
        document.getElementById('reminder-modal').classList.remove('show');
    },

    async save(e) {
        if (e) e.preventDefault();
        const id = document.getElementById('reminder-id').value;
        const data = {
            title: document.getElementById('reminder-title').value,
            type: document.getElementById('reminder-type').value,
            dueDateTime: document.getElementById('reminder-dueDateTime').value,
            description: document.getElementById('reminder-description').value,
            contactId: document.getElementById('reminder-contactId').value ? parseInt(document.getElementById('reminder-contactId').value) : null,
            dealId: document.getElementById('reminder-dealId').value ? parseInt(document.getElementById('reminder-dealId').value) : null
        };
        try {
            if (id) {
                await API.put(`/reminders/${id}`, data);
                showToast('Reminder updated', 'success');
            } else {
                await API.post('/reminders', data);
                showToast('Reminder created', 'success');
            }
            this.closeModal();
            this.render();
        } catch (err) {
            showToast(err.message || 'Failed to save reminder', 'error');
        }
    },

    async markDone(id) {
        try {
            await API.put(`/reminders/${id}/status`, { status: 'DONE' });
            showToast('Reminder marked as done', 'success');
            this.render();
        } catch (e) { showToast('Failed to update', 'error'); }
    },

    async dismiss(id) {
        try {
            await API.put(`/reminders/${id}/status`, { status: 'DISMISSED' });
            showToast('Reminder dismissed', 'info');
            this.render();
        } catch (e) { showToast('Failed to update', 'error'); }
    },

    async remove(id) {
        if (!confirm('Delete this reminder?')) return;
        try {
            await API.delete(`/reminders/${id}`);
            showToast('Reminder deleted', 'success');
            this.render();
        } catch (e) { showToast('Failed to delete', 'error'); }
    }
};

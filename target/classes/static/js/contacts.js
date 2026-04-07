// ===== Contacts Module =====
const Contacts = {
    contacts: [],

    async render() {
        const content = document.getElementById('page-content');
        content.innerHTML = '<div class="loading-overlay"><div class="spinner"></div></div>';

        try {
            this.contacts = await API.get('/contacts');
            content.innerHTML = this.buildHTML();
        } catch (err) {
            content.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><h3>Failed to load contacts</h3></div>`;
        }
    },

    buildHTML() {
        return `
            <div class="toolbar">
                <div class="toolbar-left">
                    <div class="search-bar">
                        <span class="search-icon">🔍</span>
                        <input type="text" placeholder="Search contacts..." id="contact-search" oninput="Contacts.search(this.value)">
                    </div>
                </div>
                <div class="toolbar-right">
                    <button class="btn btn-primary" onclick="Contacts.openModal()">
                        + Add Contact
                    </button>
                </div>
            </div>

            <div class="card" style="padding:0;overflow:hidden;">
                <div class="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Email</th>
                                <th>Phone</th>
                                <th>Company</th>
                                <th>Owner</th>
                                <th>Created</th>
                                <th style="width:100px;">Actions</th>
                            </tr>
                        </thead>
                        <tbody id="contacts-table-body">
                            ${this.buildRows(this.contacts)}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    },

    buildRows(contacts) {
        if (!contacts.length) {
            return '<tr><td colspan="7"><div class="empty-state"><div class="icon">👥</div><h3>No contacts yet</h3><p>Add your first contact to get started</p></div></td></tr>';
        }

        return contacts.map(c => `
            <tr>
                <td>
                    <div style="display:flex;align-items:center;gap:10px;">
                        <div class="user-avatar" style="width:32px;height:32px;font-size:0.75rem;">
                            ${(c.firstName || '?').charAt(0)}${(c.lastName || '?').charAt(0)}
                        </div>
                        <div>
                            <div class="fw-bold">${escapeHtml(c.firstName)} ${escapeHtml(c.lastName)}</div>
                        </div>
                    </div>
                </td>
                <td>${escapeHtml(c.email) || '—'}</td>
                <td>${escapeHtml(c.phone) || '—'}</td>
                <td>${escapeHtml(c.company) || '—'}</td>
                <td>${escapeHtml(c.ownerName) || '—'}</td>
                <td>${formatDate(c.createdAt)}</td>
                <td>
                    <div style="display:flex;gap:4px;">
                        <button class="btn btn-icon btn-secondary btn-sm" onclick="Contacts.edit(${c.id})" title="Edit">✏️</button>
                        <button class="btn btn-icon btn-secondary btn-sm" onclick="Contacts.remove(${c.id})" title="Delete">🗑️</button>
                    </div>
                </td>
            </tr>
        `).join('');
    },

    async search(query) {
        try {
            if (query.trim().length === 0) {
                this.contacts = await API.get('/contacts');
            } else {
                this.contacts = await API.get('/contacts/search?q=' + encodeURIComponent(query));
            }
            document.getElementById('contacts-table-body').innerHTML = this.buildRows(this.contacts);
        } catch (e) {
            console.error(e);
        }
    },

    openModal(contact = null) {
        const modal = document.getElementById('contact-modal');
        document.getElementById('contact-modal-title').textContent = contact ? 'Edit Contact' : 'Add Contact';
        document.getElementById('contact-id').value = contact ? contact.id : '';
        document.getElementById('contact-firstName').value = contact ? contact.firstName : '';
        document.getElementById('contact-lastName').value = contact ? contact.lastName : '';
        document.getElementById('contact-email').value = contact ? (contact.email || '') : '';
        document.getElementById('contact-phone').value = contact ? (contact.phone || '') : '';
        document.getElementById('contact-company').value = contact ? (contact.company || '') : '';
        document.getElementById('contact-address').value = contact ? (contact.address || '') : '';
        document.getElementById('contact-notes').value = contact ? (contact.notes || '') : '';
        modal.classList.add('show');
    },

    closeModal() {
        document.getElementById('contact-modal').classList.remove('show');
    },

    async edit(id) {
        const contact = this.contacts.find(c => c.id === id);
        if (contact) this.openModal(contact);
    },

    async save(e) {
        if (e) e.preventDefault();
        const id = document.getElementById('contact-id').value;
        const data = {
            firstName: document.getElementById('contact-firstName').value,
            lastName: document.getElementById('contact-lastName').value,
            email: document.getElementById('contact-email').value,
            phone: document.getElementById('contact-phone').value,
            company: document.getElementById('contact-company').value,
            address: document.getElementById('contact-address').value,
            notes: document.getElementById('contact-notes').value
        };

        try {
            if (id) {
                await API.put(`/contacts/${id}`, data);
                showToast('Contact updated successfully', 'success');
            } else {
                await API.post('/contacts', data);
                showToast('Contact created successfully', 'success');
            }
            this.closeModal();
            this.render();
        } catch (err) {
            showToast(err.message || 'Failed to save contact', 'error');
        }
    },

    async remove(id) {
        if (!confirm('Are you sure you want to delete this contact?')) return;
        try {
            await API.delete(`/contacts/${id}`);
            showToast('Contact deleted', 'success');
            this.render();
        } catch (err) {
            showToast(err.message || 'Failed to delete contact', 'error');
        }
    }
};

// ===== Deals Module =====
const Deals = {
    deals: [],
    stages: [],
    contactsList: [],

    async render() {
        const content = document.getElementById('page-content');
        content.innerHTML = '<div class="loading-overlay"><div class="spinner"></div></div>';

        try {
            [this.deals, this.stages, this.contactsList] = await Promise.all([
                API.get('/deals'),
                API.get('/stages'),
                API.get('/contacts')
            ]);
            content.innerHTML = this.buildHTML();
        } catch (err) {
            content.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><h3>Failed to load deals</h3></div>`;
        }
    },

    buildHTML() {
        return `
            <div class="toolbar">
                <div class="toolbar-left">
                    <div class="search-bar">
                        <span class="search-icon">🔍</span>
                        <input type="text" placeholder="Search deals..." id="deal-search" oninput="Deals.search(this.value)">
                    </div>
                </div>
                <div class="toolbar-right">
                    <button class="btn btn-primary" onclick="Deals.openModal()">
                        + Add Deal
                    </button>
                </div>
            </div>

            <div class="card" style="padding:0;overflow:hidden;">
                <div class="table-container">
                    <table>
                        <thead>
                            <tr>
                                <th>Deal</th>
                                <th>Value</th>
                                <th>Contact</th>
                                <th>Stage</th>
                                <th>Close Date</th>
                                <th>Owner</th>
                                <th style="width:100px;">Actions</th>
                            </tr>
                        </thead>
                        <tbody id="deals-table-body">
                            ${this.buildRows(this.deals)}
                        </tbody>
                    </table>
                </div>
            </div>
        `;
    },

    buildRows(deals) {
        if (!deals.length) {
            return '<tr><td colspan="7"><div class="empty-state"><div class="icon">💰</div><h3>No deals yet</h3><p>Create your first deal to track your pipeline</p></div></td></tr>';
        }

        return deals.map(d => `
            <tr>
                <td>
                    <div class="fw-bold">${escapeHtml(d.title)}</div>
                    ${d.description ? '<div class="text-muted" style="font-size:0.78rem;max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">' + escapeHtml(d.description) + '</div>' : ''}
                </td>
                <td><span class="text-success fw-bold">${formatCurrency(d.value)}</span></td>
                <td>${escapeHtml(d.contactName) || '—'}</td>
                <td>
                    <span class="stage-badge" style="background:${d.stageColor || '#6366f1'}20;color:${d.stageColor || '#6366f1'}">
                        <span class="stage-dot" style="background:${d.stageColor || '#6366f1'}"></span>
                        ${escapeHtml(d.stageName) || '—'}
                    </span>
                </td>
                <td>${formatDate(d.expectedCloseDate)}</td>
                <td>${escapeHtml(d.ownerName) || '—'}</td>
                <td>
                    <div style="display:flex;gap:4px;">
                        <button class="btn btn-icon btn-secondary btn-sm" onclick="Deals.edit(${d.id})" title="Edit">✏️</button>
                        <button class="btn btn-icon btn-secondary btn-sm" onclick="Deals.remove(${d.id})" title="Delete">🗑️</button>
                    </div>
                </td>
            </tr>
        `).join('');
    },

    async search(query) {
        try {
            if (query.trim().length === 0) {
                this.deals = await API.get('/deals');
            } else {
                this.deals = await API.get('/deals/search?q=' + encodeURIComponent(query));
            }
            document.getElementById('deals-table-body').innerHTML = this.buildRows(this.deals);
        } catch (e) {
            console.error(e);
        }
    },

    async openModal(deal = null) {
        // Populate dropdowns
        if (!this.stages.length) this.stages = await API.get('/stages');
        if (!this.contactsList.length) this.contactsList = await API.get('/contacts');

        const stageSelect = document.getElementById('deal-stageId');
        stageSelect.innerHTML = '<option value="">Select Stage</option>' +
            this.stages.map(s => `<option value="${s.id}">${s.name}</option>`).join('');

        const contactSelect = document.getElementById('deal-contactId');
        contactSelect.innerHTML = '<option value="">Select Contact</option>' +
            this.contactsList.map(c => `<option value="${c.id}">${c.firstName} ${c.lastName}</option>`).join('');

        document.getElementById('deal-modal-title').textContent = deal ? 'Edit Deal' : 'Add Deal';
        document.getElementById('deal-id').value = deal ? deal.id : '';
        document.getElementById('deal-title').value = deal ? deal.title : '';
        document.getElementById('deal-value').value = deal ? deal.value : '';
        document.getElementById('deal-closeDate').value = deal ? (deal.expectedCloseDate || '') : '';
        document.getElementById('deal-description').value = deal ? (deal.description || '') : '';

        if (deal) {
            stageSelect.value = deal.stageId || '';
            contactSelect.value = deal.contactId || '';
        }

        document.getElementById('deal-modal').classList.add('show');
    },

    closeModal() {
        document.getElementById('deal-modal').classList.remove('show');
    },

    async edit(id) {
        const deal = this.deals.find(d => d.id === id);
        if (deal) this.openModal(deal);
    },

    async save(e) {
        if (e) e.preventDefault();
        const id = document.getElementById('deal-id').value;
        const data = {
            title: document.getElementById('deal-title').value,
            value: parseFloat(document.getElementById('deal-value').value) || 0,
            expectedCloseDate: document.getElementById('deal-closeDate').value,
            contactId: document.getElementById('deal-contactId').value ? parseInt(document.getElementById('deal-contactId').value) : null,
            stageId: document.getElementById('deal-stageId').value ? parseInt(document.getElementById('deal-stageId').value) : null,
            description: document.getElementById('deal-description').value
        };

        try {
            if (id) {
                await API.put(`/deals/${id}`, data);
                showToast('Deal updated successfully', 'success');
            } else {
                await API.post('/deals', data);
                showToast('Deal created successfully', 'success');
            }
            this.closeModal();
            this.render();
        } catch (err) {
            showToast(err.message || 'Failed to save deal', 'error');
        }
    },

    async remove(id) {
        if (!confirm('Are you sure you want to delete this deal?')) return;
        try {
            await API.delete(`/deals/${id}`);
            showToast('Deal deleted', 'success');
            this.render();
        } catch (err) {
            showToast(err.message || 'Failed to delete deal', 'error');
        }
    }
};

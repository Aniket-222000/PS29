// ===== Pipeline Kanban Board Module =====
const Pipeline = {
    stages: [],
    deals: [],

    async render() {
        const content = document.getElementById('page-content');
        content.innerHTML = '<div class="loading-overlay"><div class="spinner"></div></div>';

        try {
            [this.stages, this.deals] = await Promise.all([
                API.get('/stages'),
                API.get('/deals')
            ]);
            content.innerHTML = this.buildHTML();
            this.initDragAndDrop();
        } catch (err) {
            content.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><h3>Failed to load pipeline</h3></div>`;
        }
    },

    buildHTML() {
        const totalValue = this.deals.reduce((sum, d) => sum + (parseFloat(d.value) || 0), 0);

        return `
            <div class="toolbar">
                <div class="toolbar-left">
                    <span class="text-muted">Total Pipeline: </span>
                    <span class="fw-bold text-success" style="font-size:1.1rem;">${formatCurrency(totalValue)}</span>
                    <span class="text-muted" style="margin-left:12px;">${this.deals.length} deals</span>
                </div>
                <div class="toolbar-right">
                    <button class="btn btn-primary" onclick="Deals.openModal()">
                        + Add Deal
                    </button>
                </div>
            </div>

            <div class="kanban-board" id="kanban-board">
                ${this.stages.map(stage => this.buildColumn(stage)).join('')}
            </div>
        `;
    },

    buildColumn(stage) {
        const stageDeals = this.deals.filter(d => d.stageId === stage.id);
        const stageValue = stageDeals.reduce((sum, d) => sum + (parseFloat(d.value) || 0), 0);

        return `
            <div class="kanban-column" data-stage-id="${stage.id}">
                <div class="kanban-column-header" style="border-top: 3px solid ${stage.color || '#6366f1'};">
                    <div class="kanban-column-title">
                        <span class="stage-dot" style="background:${stage.color || '#6366f1'};width:10px;height:10px;border-radius:50%;display:inline-block;"></span>
                        ${escapeHtml(stage.name)}
                        <span class="kanban-column-count">${stageDeals.length}</span>
                    </div>
                    <div style="font-size:0.78rem;color:var(--text-muted);">${formatCurrency(stageValue)}</div>
                </div>
                <div class="kanban-column-body" data-stage-id="${stage.id}"
                     ondragover="Pipeline.onDragOver(event)" ondrop="Pipeline.onDrop(event, ${stage.id})"
                     ondragleave="Pipeline.onDragLeave(event)">
                    ${stageDeals.length === 0 
                        ? '<div class="empty-state" style="padding:24px;"><p style="font-size:0.78rem;">Drop deals here</p></div>'
                        : stageDeals.map(d => this.buildCard(d)).join('')}
                </div>
            </div>
        `;
    },

    buildCard(deal) {
        return `
            <div class="kanban-card" draggable="true" data-deal-id="${deal.id}"
                 ondragstart="Pipeline.onDragStart(event, ${deal.id})">
                <div class="kanban-card-title">${escapeHtml(deal.title)}</div>
                <div class="kanban-card-value">${formatCurrency(deal.value)}</div>
                <div class="kanban-card-meta">
                    ${deal.contactName ? '<span>👤 ' + escapeHtml(deal.contactName) + '</span>' : ''}
                    ${deal.expectedCloseDate ? '<span>📅 ' + formatDate(deal.expectedCloseDate) + '</span>' : ''}
                    ${deal.ownerName ? '<span>🧑 ' + escapeHtml(deal.ownerName) + '</span>' : ''}
                </div>
            </div>
        `;
    },

    // ---- Drag & Drop ----
    draggedDealId: null,

    initDragAndDrop() {
        // Touch support for mobile
        const cards = document.querySelectorAll('.kanban-card');
        cards.forEach(card => {
            card.addEventListener('dragend', () => {
                card.classList.remove('dragging');
            });
        });
    },

    onDragStart(event, dealId) {
        this.draggedDealId = dealId;
        event.dataTransfer.effectAllowed = 'move';
        event.dataTransfer.setData('text/plain', dealId);
        event.target.classList.add('dragging');
    },

    onDragOver(event) {
        event.preventDefault();
        event.dataTransfer.dropEffect = 'move';
        event.currentTarget.classList.add('drag-over');
    },

    onDragLeave(event) {
        event.currentTarget.classList.remove('drag-over');
    },

    async onDrop(event, stageId) {
        event.preventDefault();
        event.currentTarget.classList.remove('drag-over');

        const dealId = this.draggedDealId || event.dataTransfer.getData('text/plain');
        if (!dealId) return;

        // Find the deal
        const deal = this.deals.find(d => d.id == dealId);
        if (!deal || deal.stageId === stageId) return;

        try {
            await API.put(`/deals/${dealId}/stage`, { stageId: stageId });
            showToast('Deal moved to ' + (this.stages.find(s => s.id === stageId)?.name || 'stage'), 'success');
            this.render(); // Re-render the whole board
        } catch (err) {
            showToast('Failed to move deal', 'error');
        }

        this.draggedDealId = null;
    }
};

// ===== Dashboard Module =====
const Dashboard = {
    async render() {
        const content = document.getElementById('page-content');
        content.innerHTML = '<div class="loading-overlay"><div class="spinner"></div></div>';

        try {
            const stats = await API.get('/dashboard/stats');
            content.innerHTML = this.buildHTML(stats);
        } catch (err) {
            content.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><h3>Failed to load dashboard</h3><p>${err.message}</p></div>`;
        }
    },

    buildHTML(stats) {
        const stageChartBars = this.buildStageChart(stats.dealsByStage || []);
        const recentActivitiesHTML = this.buildRecentActivities(stats.recentActivities || []);

        return `
            <!-- Stats Cards -->
            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-icon">👥</div>
                    <div class="stat-content">
                        <div class="stat-label">Total Contacts</div>
                        <div class="stat-value">${stats.totalContacts || 0}</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon">💰</div>
                    <div class="stat-content">
                        <div class="stat-label">Total Deals</div>
                        <div class="stat-value">${stats.totalDeals || 0}</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon">💎</div>
                    <div class="stat-content">
                        <div class="stat-label">Pipeline Value</div>
                        <div class="stat-value">${formatCurrency(stats.totalPipelineValue)}</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon">📋</div>
                    <div class="stat-content">
                        <div class="stat-label">Activities</div>
                        <div class="stat-value">${stats.totalActivities || 0}</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon">⏰</div>
                    <div class="stat-content">
                        <div class="stat-label">Pending Reminders</div>
                        <div class="stat-value">${stats.pendingReminders || 0}</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon">🔴</div>
                    <div class="stat-content">
                        <div class="stat-label">Overdue</div>
                        <div class="stat-value text-danger">${stats.overdueReminders || 0}</div>
                    </div>
                </div>
            </div>

            <!-- Charts Row -->
            <div class="grid-2 mb-3">
                <div class="chart-container">
                    <div class="card-header">
                        <h3 class="card-title">Deals by Stage</h3>
                    </div>
                    <div class="bar-chart" id="stage-chart">
                        ${stageChartBars}
                    </div>
                </div>
                <div class="chart-container">
                    <div class="card-header">
                        <h3 class="card-title">Pipeline Value by Stage</h3>
                    </div>
                    <div class="bar-chart" id="value-chart">
                        ${this.buildValueChart(stats.dealsByStage || [])}
                    </div>
                </div>
            </div>

            <!-- Recent Activities -->
            <div class="card">
                <div class="card-header">
                    <h3 class="card-title">Recent Activities</h3>
                    <button class="btn btn-sm btn-secondary" onclick="App.navigate('activities')">View All</button>
                </div>
                ${recentActivitiesHTML}
            </div>
        `;
    },

    buildStageChart(stages) {
        if (!stages.length) return '<div class="empty-state"><p>No data yet</p></div>';
        const maxCount = Math.max(...stages.map(s => s.dealCount), 1);
        
        return stages.map(s => {
            const height = Math.max((s.dealCount / maxCount) * 160, 4);
            return `
                <div class="bar-chart-item">
                    <div class="bar-chart-value">${s.dealCount}</div>
                    <div class="bar-chart-bar" style="height:${height}px;background:${s.stageColor || '#6366f1'}" title="${s.stageName}: ${s.dealCount} deals"></div>
                    <div class="bar-chart-label">${s.stageName}</div>
                </div>
            `;
        }).join('');
    },

    buildValueChart(stages) {
        if (!stages.length) return '<div class="empty-state"><p>No data yet</p></div>';
        const maxValue = Math.max(...stages.map(s => parseFloat(s.totalValue) || 0), 1);
        
        return stages.map(s => {
            const val = parseFloat(s.totalValue) || 0;
            const height = Math.max((val / maxValue) * 160, 4);
            return `
                <div class="bar-chart-item">
                    <div class="bar-chart-value">${formatCurrency(val)}</div>
                    <div class="bar-chart-bar" style="height:${height}px;background:${s.stageColor || '#6366f1'}" title="${s.stageName}: ${formatCurrency(val)}"></div>
                    <div class="bar-chart-label">${s.stageName}</div>
                </div>
            `;
        }).join('');
    },

    buildRecentActivities(activities) {
        if (!activities.length) {
            return '<div class="empty-state"><div class="icon">📋</div><h3>No activities yet</h3><p>Start logging calls, meetings, and notes</p></div>';
        }

        const typeIcons = { CALL: '📞', MEETING: '🤝', EMAIL: '📧', NOTE: '📝' };

        return `
            <div class="timeline">
                ${activities.map(a => `
                    <div class="timeline-item ${(a.type || '').toLowerCase()}">
                        <div class="timeline-date">${typeIcons[a.type] || '📌'} ${formatDateTime(a.activityDate)}</div>
                        <div class="timeline-title">${escapeHtml(a.subject)}</div>
                        <div class="timeline-body">
                            ${a.contactName ? '<strong>' + escapeHtml(a.contactName) + '</strong>' : ''}
                            ${a.dealTitle ? ' · ' + escapeHtml(a.dealTitle) : ''}
                            ${a.description ? '<br>' + escapeHtml(a.description) : ''}
                        </div>
                    </div>
                `).join('')}
            </div>
        `;
    }
};

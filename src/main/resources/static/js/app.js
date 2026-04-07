// ===== Main Application Router =====
const App = {
    currentPage: 'dashboard',

    init() {
        Notifications.init();
        this.navigate('dashboard');
    },

    navigate(page) {
        this.currentPage = page;

        // Update page title
        const titles = {
            dashboard: 'Dashboard',
            pipeline: 'Pipeline',
            contacts: 'Contacts',
            deals: 'Deals',
            activities: 'Activities',
            reminders: 'Reminders'
        };
        document.getElementById('page-title').textContent = titles[page] || page;

        // Update active nav
        document.querySelectorAll('.nav-item').forEach(item => {
            item.classList.toggle('active', item.dataset.page === page);
        });

        // Render the page
        switch (page) {
            case 'dashboard': Dashboard.render(); break;
            case 'pipeline': Pipeline.render(); break;
            case 'contacts': Contacts.render(); break;
            case 'deals': Deals.render(); break;
            case 'activities': Activities.render(); break;
            case 'reminders': Reminders.render(); break;
            default: Dashboard.render();
        }
    }
};

// ===== App Bootstrap =====
document.addEventListener('DOMContentLoaded', () => {
    if (API.isAuthenticated()) {
        Auth.showApp();
        App.init();
    } else {
        Auth.showAuthPage();
    }
});

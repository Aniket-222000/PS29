// ===== Authentication Module =====
const Auth = {
    showLogin() {
        document.getElementById('login-form').classList.remove('hidden');
        document.getElementById('register-form').classList.add('hidden');
        document.getElementById('login-tab').classList.add('active');
        document.getElementById('register-tab').classList.remove('active');
        document.getElementById('auth-error').classList.remove('show');
    },

    showRegister() {
        document.getElementById('login-form').classList.add('hidden');
        document.getElementById('register-form').classList.remove('hidden');
        document.getElementById('login-tab').classList.remove('active');
        document.getElementById('register-tab').classList.add('active');
        document.getElementById('auth-error').classList.remove('show');
    },

    showAuthPage() {
        document.getElementById('auth-page').classList.remove('hidden');
        document.getElementById('app-container').classList.add('hidden');
    },

    showApp() {
        document.getElementById('auth-page').classList.add('hidden');
        document.getElementById('app-container').classList.remove('hidden');
        
        const user = API.getUser();
        if (user) {
            document.getElementById('user-display-name').textContent = user.fullName || user.username;
            document.getElementById('user-display-role').textContent = user.role;
            document.getElementById('user-avatar').textContent = (user.fullName || user.username).charAt(0).toUpperCase();
        }
    },

    showError(msg) {
        const el = document.getElementById('auth-error');
        el.textContent = msg;
        el.classList.add('show');
    },

    async login(e) {
        e.preventDefault();
        const username = document.getElementById('login-username').value;
        const password = document.getElementById('login-password').value;

        try {
            const res = await API.post('/auth/login', { username, password });
            API.setToken(res.token);
            API.setUser({ username: res.username, fullName: res.fullName, role: res.role, userId: res.userId });
            Auth.showApp();
            App.init();
            showToast('Welcome back, ' + res.fullName + '!', 'success');
        } catch (err) {
            Auth.showError(err.message || 'Invalid username or password');
        }
    },

    async register(e) {
        e.preventDefault();
        const fullName = document.getElementById('reg-fullname').value;
        const username = document.getElementById('reg-username').value;
        const email = document.getElementById('reg-email').value;
        const password = document.getElementById('reg-password').value;

        try {
            const res = await API.post('/auth/register', { fullName, username, email, password });
            API.setToken(res.token);
            API.setUser({ username: res.username, fullName: res.fullName, role: res.role, userId: res.userId });
            Auth.showApp();
            App.init();
            showToast('Account created! Welcome, ' + res.fullName + '!', 'success');
        } catch (err) {
            Auth.showError(err.message || 'Registration failed');
        }
    },

    logout() {
        API.clearToken();
        Auth.showAuthPage();
        showToast('Logged out successfully', 'info');
    }
};

const API_BASE = 'http://localhost:8080/api';

const auth = {
    setToken: (token) => localStorage.setItem('token', token),
    getToken: () => localStorage.getItem('token'),
    setUser: (user) => localStorage.setItem('user', JSON.stringify(user)),
    getUser: () => JSON.parse(localStorage.getItem('user')),
    logout: () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = 'login.html';
    },
    isLoggedIn: () => !!localStorage.getItem('token')
};

async function apiRequest(endpoint, method = 'GET', body = null) {
    const headers = {
        'Content-Type': 'application/json'
    };

    const token = auth.getToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    const config = {
        method,
        headers
    };

    if (body) {
        config.body = JSON.stringify(body);
    }

    try {
        const response = await fetch(`${API_BASE}${endpoint}`, config);
        
        if (response.status === 401 && !endpoint.includes('/auth/login')) {
            auth.logout();
            return;
        }

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || 'Something went wrong');
        }

        if (response.status === 204) return null;
        return await response.json();
    } catch (err) {
        console.error('API Error:', err);
        throw err;
    }
}

// Global Auth Guard logic
function checkAuth() {
    const path = window.location.pathname;
    const user = auth.getUser();

    if (!auth.isLoggedIn() && !path.includes('login.html') && !path.includes('register.html') && path !== '/' && !path.includes('index.html')) {
        window.location.href = 'login.html';
        return;
    }

    if (auth.isLoggedIn()) {
        // Simple role-based redirect protection
        if (path.includes('dashboard-admin.html') && user.role !== 'ADMIN') window.location.href = 'index.html';
        if (path.includes('dashboard-tutor.html') && user.role !== 'TUTOR') window.location.href = 'index.html';
        if (path.includes('dashboard-student.html') && user.role !== 'STUDENT') window.location.href = 'index.html';
    }
}

document.addEventListener('DOMContentLoaded', () => {
    // Basic navigation update based on auth
    const navLinks = document.querySelector('.nav-links');
    if (navLinks) {
        if (auth.isLoggedIn()) {
            const user = auth.getUser();
            let dashboardLink = 'dashboard-student.html';
            if (user.role === 'TUTOR') dashboardLink = 'dashboard-tutor.html';
            if (user.role === 'ADMIN') dashboardLink = 'dashboard-admin.html';

            navLinks.innerHTML = `
                <a href="index.html">Browse</a>
                <a href="${dashboardLink}">Dashboard</a>
                <a href="#" onclick="auth.logout()">Logout</a>
                <span class="btn btn-primary">${user.name}</span>
            `;
        } else {
            navLinks.innerHTML = `
                <a href="index.html">Browse</a>
                <a href="login.html">Login</a>
                <a href="register.html" class="btn btn-primary">Join Now</a>
            `;
        }
    }
});

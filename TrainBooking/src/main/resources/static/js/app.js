const API_URL = 'http://localhost:8080/api';

// State
let currentUser = null;
let currentToken = null;

// DOM Elements
const pages = document.querySelectorAll('.page');
const navLinks = {
    home: document.getElementById('nav-home'),
    search: document.getElementById('nav-search'),
    bookings: document.getElementById('nav-bookings'),
    admin: document.getElementById('nav-admin')
};

const modal = document.getElementById('auth-modal');
const authForm = document.getElementById('auth-form');

// Initialize
function init() {
    // Check local storage for token
    const token = localStorage.getItem('token');
    const user = localStorage.getItem('user');
    
    if (token && user) {
        currentToken = token;
        currentUser = JSON.parse(user);
        updateUIForAuth();
    }

    setupEventListeners();
}

// Navigation
function showPage(pageId) {
    pages.forEach(p => p.classList.add('hidden'));
    document.getElementById(`page-${pageId}`).classList.remove('hidden');
    
    Object.values(navLinks).forEach(link => link.classList.remove('active'));
    if(navLinks[pageId]) navLinks[pageId].classList.add('active');

    if (pageId === 'bookings') fetchBookings();
}

// Event Listeners
function setupEventListeners() {
    document.getElementById('nav-home').addEventListener('click', () => showPage('home'));
    document.getElementById('nav-search').addEventListener('click', () => showPage('search'));
    document.getElementById('nav-bookings').addEventListener('click', () => showPage('bookings'));
    document.getElementById('nav-admin').addEventListener('click', () => showPage('admin'));
    document.getElementById('btn-start-search').addEventListener('click', () => showPage('search'));

    // Auth Modal
    let isLogin = true;
    const modalTitle = document.getElementById('modal-title');
    const emailGroup = document.getElementById('email-group');
    const switchText = document.getElementById('auth-switch-text');

    const openModal = (login) => {
        isLogin = login;
        modalTitle.innerText = login ? 'Login' : 'Sign Up';
        emailGroup.classList.toggle('hidden', login);
        switchText.innerHTML = login ? "Don't have an account? <a>Sign up</a>" : "Already have an account? <a>Login</a>";
        
        switchText.querySelector('a').addEventListener('click', () => {
            openModal(!isLogin);
        });
        
        modal.classList.remove('hidden');
    };

    document.getElementById('btn-login-modal').addEventListener('click', () => openModal(true));
    document.getElementById('btn-signup-modal').addEventListener('click', () => openModal(false));
    document.querySelector('.close-btn').addEventListener('click', () => modal.classList.add('hidden'));
    document.getElementById('btn-logout').addEventListener('click', logout);

    // Form Submits
    authForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('auth-username').value;
        const password = document.getElementById('auth-password').value;
        const email = document.getElementById('auth-email').value;

        if (isLogin) {
            await login(username, password);
        } else {
            await register(username, email, password);
        }
    });

    document.getElementById('search-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const source = document.getElementById('search-source').value;
        const dest = document.getElementById('search-dest').value;
        const date = document.getElementById('search-date').value;
        await searchTrains(source, dest, date);
    });
}

// API Calls
async function login(username, password) {
    try {
        const res = await fetch(`${API_URL}/auth/login`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({username, password})
        });
        const data = await res.json();
        if (res.ok) {
            currentToken = data.accessToken;
            currentUser = data;
            localStorage.setItem('token', currentToken);
            localStorage.setItem('user', JSON.stringify(currentUser));
            updateUIForAuth();
            modal.classList.add('hidden');
            alert('Logged in successfully!');
        } else {
            alert(data.message || 'Login failed');
        }
    } catch (e) {
        console.error(e);
        alert('Server error');
    }
}

async function register(username, email, password) {
    try {
        const res = await fetch(`${API_URL}/auth/register`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({username, email, password, role: 'user'})
        });
        const data = await res.json();
        if (res.ok) {
            alert('Registered successfully! Please login.');
            document.getElementById('auth-switch-text').querySelector('a').click();
        } else {
            alert(data.message || 'Registration failed');
        }
    } catch (e) {
        console.error(e);
        alert('Server error');
    }
}

function logout() {
    currentToken = null;
    currentUser = null;
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    updateUIForAuth();
    showPage('home');
}

function updateUIForAuth() {
    const isLoggedIn = !!currentToken;
    document.getElementById('btn-login-modal').classList.toggle('hidden', isLoggedIn);
    document.getElementById('btn-signup-modal').classList.toggle('hidden', isLoggedIn);
    document.getElementById('btn-logout').classList.toggle('hidden', !isLoggedIn);
    navLinks.bookings.classList.toggle('hidden', !isLoggedIn);

    const isAdmin = currentUser && currentUser.role === 'ROLE_ADMIN';
    navLinks.admin.classList.toggle('hidden', !isAdmin);
}

// Search
async function searchTrains(sourceId, destId, date) {
    try {
        const res = await fetch(`${API_URL}/bookings/search?sourceId=${sourceId}&destId=${destId}&date=${date}`);
        const schedules = await res.json();
        const container = document.getElementById('search-results');
        container.innerHTML = '';

        if (schedules.length === 0) {
            container.innerHTML = '<p style="text-align:center; padding:2rem;">No trains found for this route and date.</p>';
            return;
        }

        schedules.forEach(s => {
            const el = document.createElement('div');
            el.className = 'schedule-card';
            el.innerHTML = `
                <div class="train-info">
                    <h3>${s.train.name} (${s.train.trainNumber})</h3>
                    <div class="time-info">Departs: ${new Date(s.departureTime).toLocaleString()}</div>
                    <div class="time-info">Seats Available: ${s.availableSeats}</div>
                </div>
                <div class="booking-action">
                    <div style="font-weight:bold; margin-bottom:0.5rem; color:var(--success)">$${s.fare}</div>
                    <button class="btn-solid" onclick="bookTicket(${s.id})">Book 1 Seat</button>
                </div>
            `;
            container.appendChild(el);
        });
    } catch (e) {
        console.error(e);
        alert('Error searching trains');
    }
}

// Book
async function bookTicket(scheduleId) {
    if (!currentToken) {
        alert("Please login to book tickets!");
        document.getElementById('btn-login-modal').click();
        return;
    }

    try {
        const res = await fetch(`${API_URL}/bookings/`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${currentToken}`
            },
            body: JSON.stringify({scheduleId: scheduleId, numberOfSeats: 1})
        });

        if (res.ok) {
            alert('Ticket booked successfully!');
            showPage('bookings');
        } else {
            const err = await res.text();
            alert('Booking failed: ' + err);
        }
    } catch (e) {
        alert('Error booking ticket');
    }
}

// Fetch Bookings
async function fetchBookings() {
    if (!currentToken) return;

    try {
        const res = await fetch(`${API_URL}/bookings/my-bookings`, {
            headers: {'Authorization': `Bearer ${currentToken}`}
        });
        const bookings = await res.json();
        const container = document.getElementById('bookings-list');
        container.innerHTML = '';

        if (bookings.length === 0) {
            container.innerHTML = '<p>You have no bookings yet.</p>';
            return;
        }

        bookings.forEach(b => {
            const el = document.createElement('div');
            el.className = 'schedule-card';
            el.innerHTML = `
                <div class="train-info">
                    <h3>PNR: ${b.pnr}</h3>
                    <div class="time-info">Train: ${b.schedule.train.name}</div>
                    <div class="time-info">Status: <span style="color:${b.status === 'CONFIRMED' ? 'var(--success)' : 'var(--danger)'}">${b.status}</span></div>
                    <div class="time-info">Seats: ${b.numberOfSeats} - Total: $${b.totalAmount}</div>
                </div>
                ${b.status === 'CONFIRMED' ? `<button class="btn-outline" onclick="cancelBooking(${b.id})">Cancel</button>` : ''}
            `;
            container.appendChild(el);
        });
    } catch (e) {
        console.error(e);
    }
}

async function cancelBooking(id) {
    if(!confirm("Are you sure you want to cancel this booking?")) return;
    try {
        const res = await fetch(`${API_URL}/bookings/${id}/cancel`, {
            method: 'POST',
            headers: {'Authorization': `Bearer ${currentToken}`}
        });
        if(res.ok) {
            alert('Booking cancelled.');
            fetchBookings();
        } else {
            alert('Failed to cancel');
        }
    } catch(e) {
        alert('Error cancelling booking');
    }
}

init();

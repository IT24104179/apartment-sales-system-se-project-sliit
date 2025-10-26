// API Configuration
const API_BASE_URL = 'http://localhost:8085';

// Helper function to get auth headers
function getAuthHeaders() {
    const token = localStorage.getItem('token');
    return {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
    };
}

// Helper function to check if user is authenticated
function isAuthenticated() {
    return localStorage.getItem('token') !== null;
}

// Helper function to format currency
function formatCurrency(amount) {
    return 'LKR ' + new Intl.NumberFormat('en-LK', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }).format(amount);
}

// Helper function to format date
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    });
}

// Helper function to format datetime
function formatDateTime(dateString) {
    const date = new Date(dateString);
    return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Helper function to get status badge color
function getStatusColor(status) {
    const colors = {
        'AVAILABLE': 'bg-green-500',
        'PENDING_VERIFICATION': 'bg-yellow-500',
        'UNDER_CONTRACT': 'bg-orange-500',
        'SOLD': 'bg-red-500',
        'REMOVED': 'bg-gray-500',
        'PENDING': 'bg-yellow-500',
        'CONFIRMED': 'bg-green-500',
        'RESCHEDULED': 'bg-blue-500',
        'CANCELLED_BY_BUYER': 'bg-red-500',
        'CANCELLED_BY_AGENT': 'bg-red-500',
        'COMPLETED': 'bg-gray-500'
    };
    return colors[status] || 'bg-gray-500';
}

// Helper function to show toast notification
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    const colors = {
        'success': 'bg-green-500',
        'error': 'bg-red-500',
        'info': 'bg-blue-500',
        'warning': 'bg-yellow-500'
    };
    
    toast.className = `fixed top-20 right-4 ${colors[type]} text-white px-6 py-4 rounded-lg shadow-lg z-50 transform transition-all duration-300`;
    toast.innerHTML = `
        <div class="flex items-center">
            <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'error' ? 'exclamation-circle' : 'info-circle'} mr-3"></i>
            <span>${message}</span>
        </div>
    `;
    
    document.body.appendChild(toast);
    
    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// Helper function to handle API errors
function handleApiError(error, defaultMessage = 'An error occurred') {
    console.error('API Error:', error);
    if (error.message) {
        showToast(error.message, 'error');
    } else {
        showToast(defaultMessage, 'error');
    }
}

// Dashboard functionality

let currentUser = null;

// Protect dashboard page
if (!protectPage()) {
    throw new Error('Unauthorized');
}

// Load user profile
async function loadUserProfile() {
    currentUser = await getUserProfile();
    
    if (currentUser) {
        document.getElementById('userName').textContent = currentUser.fullName;
        document.getElementById('userRole').textContent = currentUser.role;
        document.getElementById('profileFullName').value = currentUser.fullName;
        document.getElementById('profileEmail').value = currentUser.email;
        
        // Show/hide tabs based on role
        // BUYERS: Can only see Profile and My Bookings
        // SELLERS/AGENTS: Can see Profile, My Properties, and Property Bookings (NOT My Bookings)
        // ADMIN: Can only see Profile and Admin Panel
        
        if (currentUser.role === 'BUYER') {
            // Buyers can see My Bookings tab
            document.getElementById('myBookingsTab').classList.remove('hidden');
            document.getElementById('myPropertiesTab').classList.add('hidden');
            document.getElementById('propertyBookingsTab').classList.add('hidden');
        } else if (currentUser.role === 'SELLER' || currentUser.role === 'AGENT') {
            // Sellers/Agents can see My Properties and Property Bookings
            document.getElementById('myPropertiesTab').classList.remove('hidden');
            document.getElementById('propertyBookingsTab').classList.remove('hidden');
            document.getElementById('myBookingsTab').classList.add('hidden');
        } else if (currentUser.role === 'ADMIN') {
            // Admin can only see Admin Panel
            document.getElementById('adminTab').classList.remove('hidden');
            document.getElementById('myPropertiesTab').classList.add('hidden');
            document.getElementById('myBookingsTab').classList.add('hidden');
            document.getElementById('propertyBookingsTab').classList.add('hidden');
        }
    }
}

// Tab switching
function setupTabs() {
    const tabs = document.querySelectorAll('.tab-button');
    const contents = document.querySelectorAll('.tab-content');
    
    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            // Remove active class from all tabs
            tabs.forEach(t => {
                t.classList.remove('active', 'border-blue-600', 'text-blue-600');
                t.classList.add('border-transparent', 'text-gray-500');
            });
            
            // Add active class to clicked tab
            tab.classList.add('active', 'border-blue-600', 'text-blue-600');
            tab.classList.remove('border-transparent', 'text-gray-500');
            
            // Hide all content
            contents.forEach(content => content.classList.add('hidden'));
            
            // Show corresponding content
            const tabId = tab.id.replace('Tab', 'Content');
            document.getElementById(tabId).classList.remove('hidden');
            
            // Load data based on tab
            if (tab.id === 'myPropertiesTab') {
                loadMyProperties();
            } else if (tab.id === 'myBookingsTab') {
                loadMyBookings();
            } else if (tab.id === 'propertyBookingsTab') {
                loadPropertyBookings();
            } else if (tab.id === 'adminTab') {
                loadAdminData();
            }
        });
    });
}

// Update profile
document.getElementById('profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const fullName = document.getElementById('profileFullName').value;
    const email = document.getElementById('profileEmail').value;
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/auth/profile`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify({ fullName, email })
        });
        
        if (response.ok) {
            const updatedUser = await response.json();
            currentUser = updatedUser;
            localStorage.setItem('userName', updatedUser.fullName);
            showAlert('profileAlert', 'Profile updated successfully!', 'success');
            document.getElementById('userName').textContent = updatedUser.fullName;
        } else {
            const error = await response.text();
            throw new Error(error);
        }
    } catch (error) {
        showAlert('profileAlert', error.message || 'Failed to update profile', 'error');
    }
});

// Delete account
document.getElementById('deleteAccountBtn').addEventListener('click', async () => {
    if (!confirm('Are you sure you want to delete your account? This action cannot be undone.')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/auth/profile`, {
            method: 'DELETE',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            showToast('Account deleted successfully', 'success');
            logout();
        } else {
            throw new Error('Failed to delete account');
        }
    } catch (error) {
        showAlert('profileAlert', error.message, 'error');
    }
});

// Load my properties
async function loadMyProperties() {
    const container = document.getElementById('myPropertiesList');
    
    // Check if user has permission
    if (currentUser.role !== 'SELLER' && currentUser.role !== 'AGENT') {
        container.innerHTML = `
            <div class="text-center py-8 text-red-600">
                <i class="fas fa-exclamation-circle text-4xl mb-2"></i>
                <p>Only Sellers and Agents can manage properties.</p>
            </div>
        `;
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/properties/my-properties`, {
            method: 'GET',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            const properties = await response.json();
            displayMyProperties(properties, container);
        } else {
            throw new Error('Failed to load properties');
        }
    } catch (error) {
        console.error('Error loading properties:', error);
        container.innerHTML = `
            <div class="text-center py-8 text-red-600">
                <i class="fas fa-exclamation-circle text-3xl mb-2"></i>
                <p>Failed to load properties</p>
            </div>
        `;
    }
}

// Display my properties
function displayMyProperties(properties, container) {
    if (properties.length === 0) {
        container.innerHTML = `
            <div class="text-center py-8 text-gray-600">
                <i class="fas fa-home text-4xl mb-2"></i>
                <p>You haven't listed any properties yet.</p>
                <p class="text-sm mt-2">Click "Add Property" to create your first listing.</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = properties.map(prop => `
        <div class="bg-white border border-gray-200 rounded-lg overflow-hidden hover:shadow-md transition">
            <div class="flex">
                <div class="w-48 h-32 bg-gray-300 flex-shrink-0">
                    <img src="${prop.mainImageUrl || 'https://via.placeholder.com/200x150?text=No+Image'}" 
                         alt="${prop.title}" 
                         class="w-full h-full object-cover"
                         onerror="this.src='https://via.placeholder.com/200x150?text=No+Image'">
                </div>
                <div class="flex-1 p-4">
                    <div class="flex justify-between items-start mb-2">
                        <div>
                            <h3 class="text-lg font-bold text-gray-800">${prop.title}</h3>
                            <p class="text-gray-600 text-sm">${prop.locationAddress}</p>
                        </div>
                        <span class="px-3 py-1 rounded-full text-white text-xs font-semibold ${getStatusColor(prop.status)}">
                            ${prop.status.replace('_', ' ')}
                        </span>
                    </div>
                    <div class="flex items-center justify-between">
                        <div class="flex space-x-4 text-sm text-gray-600">
                            <span><i class="fas fa-bed mr-1"></i>${prop.bedrooms}</span>
                            <span><i class="fas fa-bath mr-1"></i>${prop.bathrooms}</span>
                            <span><i class="fas fa-ruler-combined mr-1"></i>${prop.squareFootage} sq ft</span>
                        </div>
                        <p class="text-xl font-bold text-blue-600">${formatCurrency(prop.price)}</p>
                    </div>
                    <div class="flex gap-2 mt-3">
                        <button onclick="editProperty(${prop.id})" 
                                class="flex-1 bg-blue-600 text-white px-4 py-2 rounded text-sm hover:bg-blue-700 transition">
                            <i class="fas fa-edit mr-1"></i>Edit
                        </button>
                        <button onclick="deleteProperty(${prop.id})" 
                                class="flex-1 bg-red-600 text-white px-4 py-2 rounded text-sm hover:bg-red-700 transition">
                            <i class="fas fa-trash mr-1"></i>Delete
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `).join('');
}

// Edit property
window.editProperty = async function(propertyId) {
    try {
        // Fetch property details
        const response = await fetch(`${API_BASE_URL}/api/properties/${propertyId}`, {
            method: 'GET',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            const property = await response.json();
            
            // Populate the edit form
            document.getElementById('editPropertyId').value = property.id;
            document.getElementById('editPropertyTitle').value = property.title;
            document.getElementById('editPropertyPrice').value = property.price;
            document.getElementById('editPropertyLocation').value = property.locationAddress;
            document.getElementById('editPropertyDescription').value = property.description;
            document.getElementById('editPropertyBedrooms').value = property.bedrooms;
            document.getElementById('editPropertyBathrooms').value = property.bathrooms;
            document.getElementById('editPropertySquareFootage').value = property.squareFootage;
            document.getElementById('editPropertyImageUrl').value = property.mainImageUrl || '';
            document.getElementById('editPropertyImageUrls').value = (property.imageUrls || []).join('\n');
            document.getElementById('editPropertyStatus').value = property.status;
            
            // Show the modal
            document.getElementById('editPropertyModal').classList.remove('hidden');
        } else {
            throw new Error('Failed to load property details');
        }
    } catch (error) {
        console.error('Error loading property:', error);
        showToast('Failed to load property details', 'error');
    }
};

// Delete property
window.deleteProperty = async function(propertyId) {
    if (!confirm('Are you sure you want to delete this property? This action cannot be undone.')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/properties/${propertyId}`, {
            method: 'DELETE',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            showToast('Property deleted successfully!', 'success');
            loadMyProperties();
        } else {
            const error = await response.text();
            throw new Error(error);
        }
    } catch (error) {
        console.error('Delete error:', error);
        showToast(error.message || 'Failed to delete property', 'error');
    }
};

// Load my bookings
async function loadMyBookings() {
    const container = document.getElementById('myBookingsList');
    
    // Check if user has permission (only BUYERS can see their bookings)
    if (currentUser.role !== 'BUYER') {
        container.innerHTML = `
            <div class="text-center py-8 text-red-600">
                <i class="fas fa-exclamation-circle text-4xl mb-2"></i>
                <p>Only Buyers can view booking requests.</p>
            </div>
        `;
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/bookings/my`, {
            method: 'GET',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            const bookings = await response.json();
            displayBookings(bookings, container, false);
        } else {
            throw new Error('Failed to load bookings');
        }
    } catch (error) {
        console.error('Error loading bookings:', error);
        container.innerHTML = `
            <div class="text-center py-8 text-red-600">
                <i class="fas fa-exclamation-circle text-3xl mb-2"></i>
                <p>Failed to load bookings</p>
            </div>
        `;
    }
}

// Load property bookings (for agents/sellers)
async function loadPropertyBookings() {
    const container = document.getElementById('propertyBookingsList');
    
    // Check if user has permission (only SELLERS and AGENTS can see property bookings)
    if (currentUser.role !== 'SELLER' && currentUser.role !== 'AGENT') {
        container.innerHTML = `
            <div class="text-center py-8 text-red-600">
                <i class="fas fa-exclamation-circle text-4xl mb-2"></i>
                <p>Only Sellers and Agents can view property bookings.</p>
            </div>
        `;
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/bookings/property-bookings`, {
            method: 'GET',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            const bookings = await response.json();
            displayBookings(bookings, container, true);
        } else {
            throw new Error('Failed to load bookings');
        }
    } catch (error) {
        console.error('Error loading bookings:', error);
        container.innerHTML = `
            <div class="text-center py-8 text-red-600">
                <i class="fas fa-exclamation-circle text-3xl mb-2"></i>
                <p>Failed to load bookings</p>
            </div>
        `;
    }
}

// Display bookings
function displayBookings(bookings, container, canManage) {
    if (bookings.length === 0) {
        container.innerHTML = `
            <div class="text-center py-8 text-gray-600">
                <i class="fas fa-calendar text-4xl mb-2"></i>
                <p>No bookings found</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = bookings.map(booking => `
        <div class="bg-white border border-gray-200 rounded-lg p-6 hover:shadow-md transition">
            <div class="flex justify-between items-start mb-4">
                <div>
                    <h3 class="text-lg font-bold text-gray-800">${booking.propertyTitle}</h3>
                    <p class="text-gray-600 text-sm">${booking.propertyLocation}</p>
                </div>
                <span class="px-3 py-1 rounded-full text-white text-sm font-semibold ${getStatusColor(booking.status)}">
                    ${booking.status.replace('_', ' ')}
                </span>
            </div>
            <div class="grid grid-cols-2 gap-4 mb-4 text-sm">
                <div>
                    <p class="text-gray-600">Buyer</p>
                    <p class="font-semibold">${booking.buyerName}</p>
                </div>
                <div>
                    <p class="text-gray-600">Requested Time</p>
                    <p class="font-semibold">${formatDateTime(booking.requestedTime)}</p>
                </div>
                ${booking.confirmedTime ? `
                <div class="col-span-2">
                    <p class="text-gray-600">Confirmed Time</p>
                    <p class="font-semibold">${formatDateTime(booking.confirmedTime)}</p>
                </div>
                ` : ''}
                ${booking.notes ? `
                <div class="col-span-2">
                    <p class="text-gray-600">Buyer's Notes</p>
                    <p class="font-semibold text-blue-700 bg-blue-50 p-3 rounded-lg border border-blue-200">
                        <i class="fas fa-sticky-note mr-2"></i>${booking.notes}
                    </p>
                </div>
                ` : ''}
            </div>
            ${canManage ? `
            <button onclick="openUpdateBookingModal(${booking.id})" 
                    class="w-full bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition">
                <i class="fas fa-edit mr-2"></i>Manage Booking
            </button>
            ` : ''}
        </div>
    `).join('');
}

// Open update booking modal
window.openUpdateBookingModal = function(bookingId) {
    document.getElementById('updateBookingId').value = bookingId;
    document.getElementById('updateBookingModal').classList.remove('hidden');
};

// Close update booking modal
document.getElementById('closeUpdateBookingModal').addEventListener('click', () => {
    document.getElementById('updateBookingModal').classList.add('hidden');
});

// Update booking
document.getElementById('updateBookingForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const bookingId = document.getElementById('updateBookingId').value;
    const status = document.getElementById('bookingStatus').value;
    const confirmedTime = document.getElementById('confirmedDateTime').value;
    const submitBtn = document.getElementById('submitUpdateBookingBtn');
    
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Updating...';
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/bookings/${bookingId}`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                status,
                confirmedTime: confirmedTime || null
            })
        });
        
        if (response.ok) {
            showToast('Booking updated successfully!', 'success');
            document.getElementById('updateBookingModal').classList.add('hidden');
            loadPropertyBookings();
        } else {
            const error = await response.text();
            throw new Error(error);
        }
    } catch (error) {
        showAlert('updateBookingAlert', error.message, 'error');
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="fas fa-check mr-2"></i>Update Booking';
    }
});

// Edit property modal handlers
document.getElementById('closeEditPropertyModal').addEventListener('click', () => {
    document.getElementById('editPropertyModal').classList.add('hidden');
});

// Edit property form submission
document.getElementById('editPropertyForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const propertyId = document.getElementById('editPropertyId').value;
    // Parse image URLs from textarea (one per line)
    const editImageUrlsText = document.getElementById('editPropertyImageUrls').value;
    const editImageUrls = editImageUrlsText
        .split('\n')
        .map(url => url.trim())
        .filter(url => url.length > 0)
        .slice(0, 8); // Limit to 8 images
    
    const updatedProperty = {
        title: document.getElementById('editPropertyTitle').value,
        description: document.getElementById('editPropertyDescription').value,
        price: parseFloat(document.getElementById('editPropertyPrice').value),
        locationAddress: document.getElementById('editPropertyLocation').value,
        bedrooms: parseInt(document.getElementById('editPropertyBedrooms').value),
        bathrooms: parseInt(document.getElementById('editPropertyBathrooms').value),
        squareFootage: parseFloat(document.getElementById('editPropertySquareFootage').value),
        mainImageUrl: document.getElementById('editPropertyImageUrl').value || null,
        imageUrls: editImageUrls,
        status: document.getElementById('editPropertyStatus').value
    };
    
    const submitBtn = document.getElementById('submitEditPropertyBtn');
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Updating...';
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/properties/${propertyId}`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify(updatedProperty)
        });
        
        if (response.ok) {
            showToast('Property updated successfully!', 'success');
            document.getElementById('editPropertyModal').classList.add('hidden');
            loadMyProperties();
        } else {
            const error = await response.text();
            throw new Error(error);
        }
    } catch (error) {
        showAlert('editPropertyAlert', error.message || 'Failed to update property', 'error');
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="fas fa-save mr-2"></i>Update Property';
    }
});

// Add property modal
document.getElementById('addPropertyBtn')?.addEventListener('click', () => {
    // Check if user has permission (only SELLERS and AGENTS can add properties)
    if (currentUser && (currentUser.role === 'SELLER' || currentUser.role === 'AGENT')) {
        document.getElementById('addPropertyModal').classList.remove('hidden');
    } else {
        showToast('Only Sellers and Agents can add properties', 'error');
    }
});

document.getElementById('closeAddPropertyModal').addEventListener('click', () => {
    document.getElementById('addPropertyModal').classList.add('hidden');
});

// Add property form
document.getElementById('addPropertyForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    // Double-check permission before submitting
    if (!currentUser || (currentUser.role !== 'SELLER' && currentUser.role !== 'AGENT')) {
        showToast('Only Sellers and Agents can add properties', 'error');
        return;
    }
    
    // Parse image URLs from textarea (one per line)
    const imageUrlsText = document.getElementById('propertyImageUrls').value;
    const imageUrls = imageUrlsText
        .split('\n')
        .map(url => url.trim())
        .filter(url => url.length > 0)
        .slice(0, 8); // Limit to 8 images
    
    const property = {
        title: document.getElementById('propertyTitle').value,
        description: document.getElementById('propertyDescription').value,
        price: parseFloat(document.getElementById('propertyPrice').value),
        locationAddress: document.getElementById('propertyLocation').value,
        bedrooms: parseInt(document.getElementById('propertyBedrooms').value),
        bathrooms: parseInt(document.getElementById('propertyBathrooms').value),
        squareFootage: parseFloat(document.getElementById('propertySquareFootage').value),
        mainImageUrl: document.getElementById('propertyImageUrl').value || null,
        imageUrls: imageUrls,
        status: 'AVAILABLE'
    };
    
    const submitBtn = document.getElementById('submitPropertyBtn');
    submitBtn.disabled = true;
    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Adding...';
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/properties`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(property)
        });
        
        if (response.ok) {
            showToast('Property added successfully!', 'success');
            document.getElementById('addPropertyModal').classList.add('hidden');
            document.getElementById('addPropertyForm').reset();
            loadMyProperties();
        } else {
            const error = await response.text();
            throw new Error(error);
        }
    } catch (error) {
        showAlert('addPropertyAlert', error.message || 'Failed to add property', 'error');
    } finally {
        submitBtn.disabled = false;
        submitBtn.innerHTML = '<i class="fas fa-plus mr-2"></i>Add Property';
    }
});

// Load admin data
async function loadAdminData() {
    await Promise.all([
        loadAdminUsers(),
        loadAdminProperties()
    ]);
}

// Load admin users
async function loadAdminUsers() {
    const container = document.getElementById('adminUsersList');
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/admin/users`, {
            method: 'GET',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            const users = await response.json();
            document.getElementById('totalUsers').textContent = users.length;
            
            container.innerHTML = users.map(user => `
                <div class="flex justify-between items-center bg-gray-50 p-4 rounded-lg">
                    <div>
                        <p class="font-semibold">${user.fullName}</p>
                        <p class="text-sm text-gray-600">${user.email} - ${user.role}</p>
                    </div>
                    <button onclick="deleteUser(${user.id})" 
                            class="text-red-600 hover:text-red-800">
                        <i class="fas fa-trash"></i>
                    </button>
                </div>
            `).join('');
        } else {
            throw new Error('Failed to load users');
        }
    } catch (error) {
        console.error('Error loading users:', error);
        container.innerHTML = '<p class="text-red-600 text-center">Failed to load users</p>';
    }
}

// Load admin properties
async function loadAdminProperties() {
    const container = document.getElementById('adminPropertiesList');
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/admin/properties/all`, {
            method: 'GET',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            const properties = await response.json();
            document.getElementById('totalProperties').textContent = properties.length;
            
            container.innerHTML = properties.map(prop => `
                <div class="flex justify-between items-center bg-gray-50 p-4 rounded-lg">
                    <div class="flex-1">
                        <p class="font-semibold">${prop.title}</p>
                        <p class="text-sm text-gray-600">${prop.locationAddress} - ${formatCurrency(prop.price)}</p>
                    </div>
                    <div class="flex items-center space-x-2">
                        <select onchange="updatePropertyStatus(${prop.id}, this.value)" 
                                class="px-3 py-1 border border-gray-300 rounded text-sm">
                            <option value="AVAILABLE" ${prop.status === 'AVAILABLE' ? 'selected' : ''}>Available</option>
                            <option value="PENDING_VERIFICATION" ${prop.status === 'PENDING_VERIFICATION' ? 'selected' : ''}>Pending</option>
                            <option value="UNDER_CONTRACT" ${prop.status === 'UNDER_CONTRACT' ? 'selected' : ''}>Under Contract</option>
                            <option value="SOLD" ${prop.status === 'SOLD' ? 'selected' : ''}>Sold</option>
                            <option value="REMOVED" ${prop.status === 'REMOVED' ? 'selected' : ''}>Removed</option>
                        </select>
                    </div>
                </div>
            `).join('');
        } else {
            throw new Error('Failed to load properties');
        }
    } catch (error) {
        console.error('Error loading properties:', error);
        container.innerHTML = '<p class="text-red-600 text-center">Failed to load properties</p>';
    }
}

// Delete user (admin)
window.deleteUser = async function(userId) {
    if (!confirm('Are you sure you want to delete this user?')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/admin/users/${userId}`, {
            method: 'DELETE',
            headers: getAuthHeaders()
        });
        
        if (response.ok) {
            showToast('User deleted successfully', 'success');
            loadAdminUsers();
        } else {
            throw new Error('Failed to delete user');
        }
    } catch (error) {
        showToast(error.message, 'error');
    }
};

// Update property status (admin)
window.updatePropertyStatus = async function(propertyId, newStatus) {
    try {
        const response = await fetch(`${API_BASE_URL}/api/admin/properties/${propertyId}/status`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify(newStatus)
        });
        
        if (response.ok) {
            showToast('Property status updated', 'success');
        } else {
            throw new Error('Failed to update status');
        }
    } catch (error) {
        showToast(error.message, 'error');
        loadAdminProperties();
    }
};

// Helper function to show alerts
function showAlert(elementId, message, type) {
    const alertDiv = document.getElementById(elementId);
    alertDiv.className = `mb-4 p-4 rounded-lg ${type === 'success' ? 'bg-green-100 text-green-800 border border-green-200' : 'bg-red-100 text-red-800 border border-red-200'}`;
    alertDiv.innerHTML = `<i class="fas fa-${type === 'success' ? 'check-circle' : 'exclamation-circle'} mr-2"></i>${message}`;
    alertDiv.classList.remove('hidden');
    
    setTimeout(() => {
        alertDiv.classList.add('hidden');
    }, 5000);
}

// Initialize dashboard
document.addEventListener('DOMContentLoaded', async () => {
    await loadUserProfile();
    setupTabs();
    
    // Hide/show Add Property button based on role
    const addPropertyBtn = document.getElementById('addPropertyBtn');
    if (addPropertyBtn && currentUser) {
        if (currentUser.role === 'SELLER' || currentUser.role === 'AGENT') {
            addPropertyBtn.classList.remove('hidden');
        } else {
            addPropertyBtn.classList.add('hidden');
        }
    }
});

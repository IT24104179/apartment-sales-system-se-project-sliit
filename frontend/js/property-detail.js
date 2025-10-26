// Property detail page functionality

let currentProperty = null;

// Create thumbnail element for image gallery
function createThumbnail(imageUrl, isMain) {
    const div = document.createElement('div');
    div.className = `relative cursor-pointer rounded-lg overflow-hidden border-2 ${isMain ? 'border-blue-600' : 'border-gray-300'} hover:border-blue-400 transition`;
    div.style.paddingBottom = '100%'; // Square aspect ratio
    
    const img = document.createElement('img');
    img.src = imageUrl;
    img.className = 'absolute inset-0 w-full h-full object-cover';
    img.onerror = () => {
        img.src = 'https://via.placeholder.com/150?text=No+Image';
    };
    
    // Click to change main image
    div.addEventListener('click', () => {
        const mainImage = document.getElementById('propertyImage');
        mainImage.src = imageUrl;
        
        // Update border styling
        document.querySelectorAll('#imageThumbnails > div').forEach(thumb => {
            thumb.className = thumb.className.replace('border-blue-600', 'border-gray-300');
        });
        div.className = div.className.replace('border-gray-300', 'border-blue-600');
    });
    
    div.appendChild(img);
    return div;
}

// Load property details
async function loadPropertyDetails() {
    const urlParams = new URLSearchParams(window.location.search);
    const propertyId = urlParams.get('id');
    
    if (!propertyId) {
        showToast('Property ID not found', 'error');
        setTimeout(() => window.location.href = 'properties.html', 2000);
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/api/properties/${propertyId}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        if (response.ok) {
            currentProperty = await response.json();
            displayPropertyDetails(currentProperty);
        } else {
            throw new Error('Property not found');
        }
    } catch (error) {
        console.error('Error loading property:', error);
        document.getElementById('loadingState').innerHTML = `
            <div class="text-center py-12">
                <i class="fas fa-exclamation-circle text-4xl text-red-500"></i>
                <p class="mt-4 text-gray-600">Failed to load property details.</p>
                <a href="properties.html" class="mt-4 inline-block bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700">
                    Back to Properties
                </a>
            </div>
        `;
    }
}

// Display property details
function displayPropertyDetails(property) {
    document.getElementById('loadingState').classList.add('hidden');
    document.getElementById('propertyContent').classList.remove('hidden');
    
    // Set property image
    const propertyImage = document.getElementById('propertyImage');
    propertyImage.src = property.mainImageUrl || 'https://via.placeholder.com/800x400?text=Property+Image';
    propertyImage.onerror = () => {
        propertyImage.src = 'https://via.placeholder.com/800x400?text=No+Image';
    };
    
    // Display image gallery if there are multiple images
    const imageGallery = document.getElementById('imageGallery');
    const imageThumbnails = document.getElementById('imageThumbnails');
    
    if (property.imageUrls && property.imageUrls.length > 0) {
        imageGallery.classList.remove('hidden');
        imageThumbnails.innerHTML = '';
        
        // Add main image as first thumbnail
        if (property.mainImageUrl) {
            const mainThumb = createThumbnail(property.mainImageUrl, true);
            imageThumbnails.appendChild(mainThumb);
        }
        
        // Add all other images
        property.imageUrls.forEach((imageUrl, index) => {
            if (imageUrl && imageUrl !== property.mainImageUrl) {
                const thumb = createThumbnail(imageUrl, false);
                imageThumbnails.appendChild(thumb);
            }
        });
    }
    
    // Set status badge
    const statusBadge = document.getElementById('statusBadge');
    statusBadge.textContent = property.status.replace('_', ' ');
    statusBadge.className = `px-4 py-2 rounded-full text-white font-semibold ${getStatusColor(property.status)}`;
    
    // Set property details
    document.getElementById('propertyTitle').textContent = property.title;
    document.getElementById('propertyLocation').innerHTML = `<i class="fas fa-map-marker-alt mr-2"></i>${property.locationAddress}`;
    document.getElementById('propertyPrice').textContent = formatCurrency(property.price);
    document.getElementById('propertyBedrooms').textContent = property.bedrooms;
    document.getElementById('propertyBathrooms').textContent = property.bathrooms;
    document.getElementById('propertySquareFootage').textContent = property.squareFootage;
    document.getElementById('propertyDescription').textContent = property.description || 'No description available.';
    document.getElementById('propertyId').textContent = `#${property.id}`;
    document.getElementById('propertyDate').textContent = formatDate(property.datePosted);
    document.getElementById('propertyStatusText').textContent = property.status.replace('_', ' ');
    
    // Set agent details
    document.getElementById('agentName').textContent = property.listedByEmail ? property.listedByEmail.split('@')[0] : 'Agent';
    document.getElementById('agentEmail').textContent = property.listedByEmail || 'N/A';
    document.getElementById('propertyListedBy').textContent = property.listedByEmail || 'N/A';
    
    // Show/hide action buttons based on status, authentication, and user role
    const actionButtons = document.getElementById('actionButtons');
    const currentUser = JSON.parse(localStorage.getItem('user'));
    
    // Admin should not see booking/deposit buttons
    if (currentUser && currentUser.role === 'ADMIN') {
        actionButtons.innerHTML = `
            <div class="flex-1 bg-gray-200 text-gray-700 px-6 py-3 rounded-lg text-center font-semibold">
                <i class="fas fa-shield-alt mr-2"></i>Admin View Only - No Booking/Offers Available
            </div>
        `;
    } else if (property.status === 'AVAILABLE' && isAuthenticated() && currentUser) {
        // Only BUYERS can book viewings and make offers
        if (currentUser.role === 'BUYER') {
            // Show the booking and offer buttons for buyers
            actionButtons.innerHTML = `
                <button id="bookViewingBtn" class="flex-1 bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition font-semibold">
                    <i class="fas fa-calendar-check mr-2"></i>Book a Viewing
                </button>
                <button id="makeOfferBtn" class="flex-1 bg-green-600 text-white px-6 py-3 rounded-lg hover:bg-green-700 transition font-semibold">
                    <i class="fas fa-dollar-sign mr-2"></i>Make an Offer
                </button>
            `;
            // Re-setup modal handlers after innerHTML change
            setupBookingModal();
            setupPaymentModal();
        } else {
            // Sellers/Agents cannot book their own or other properties
            actionButtons.innerHTML = `
                <div class="flex-1 bg-gray-200 text-gray-700 px-6 py-3 rounded-lg text-center font-semibold">
                    <i class="fas fa-info-circle mr-2"></i>Only Buyers can book viewings and make offers
                </div>
            `;
        }
    } else if (property.status !== 'AVAILABLE') {
        actionButtons.innerHTML = `
            <div class="flex-1 bg-gray-200 text-gray-700 px-6 py-3 rounded-lg text-center font-semibold">
                <i class="fas fa-info-circle mr-2"></i>This property is ${property.status.replace('_', ' ').toLowerCase()}
            </div>
        `;
    } else {
        actionButtons.innerHTML = `
            <a href="login.html" class="flex-1 bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition font-semibold text-center">
                <i class="fas fa-sign-in-alt mr-2"></i>Login to Book or Make an Offer
            </a>
        `;
    }
}

// Handle booking modal
function setupBookingModal() {
    const bookViewingBtn = document.getElementById('bookViewingBtn');
    const bookingModal = document.getElementById('bookingModal');
    const closeBookingModal = document.getElementById('closeBookingModal');
    const bookingForm = document.getElementById('bookingForm');
    
    if (bookViewingBtn) {
        bookViewingBtn.addEventListener('click', () => {
            if (!isAuthenticated()) {
                showToast('Please login to book a viewing', 'warning');
                setTimeout(() => window.location.href = 'login.html', 1000);
                return;
            }
            
            const currentUser = JSON.parse(localStorage.getItem('user'));
            if (currentUser && currentUser.role !== 'BUYER') {
                showToast('Only Buyers can book viewings', 'error');
                return;
            }
            
            bookingModal.classList.remove('hidden');
        });
    }
    
    closeBookingModal.addEventListener('click', () => {
        bookingModal.classList.add('hidden');
    });
    
    bookingForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const viewingDateTime = document.getElementById('viewingDateTime').value;
        const bookingNotes = document.getElementById('bookingNotes').value;
        const submitBtn = document.getElementById('submitBookingBtn');
        
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Requesting...';
        
        try {
            const response = await fetch(`${API_BASE_URL}/api/bookings`, {
                method: 'POST',
                headers: getAuthHeaders(),
                body: JSON.stringify({
                    propertyId: currentProperty.id,
                    requestedTime: viewingDateTime,
                    notes: bookingNotes
                })
            });
            
            if (response.ok) {
                showToast('Viewing request sent successfully!', 'success');
                bookingModal.classList.add('hidden');
                bookingForm.reset();
            } else {
                const error = await response.text();
                throw new Error(error || 'Failed to book viewing');
            }
        } catch (error) {
            console.error('Booking error:', error);
            const alertDiv = document.getElementById('bookingAlert');
            alertDiv.className = 'mb-4 p-4 rounded-lg bg-red-100 text-red-800 border border-red-200';
            alertDiv.innerHTML = `<i class="fas fa-exclamation-circle mr-2"></i>${error.message}`;
            alertDiv.classList.remove('hidden');
        } finally {
            submitBtn.disabled = false;
            submitBtn.innerHTML = '<i class="fas fa-calendar-check mr-2"></i>Request Viewing';
        }
    });
}

// Handle payment modal
function setupPaymentModal() {
    const makeOfferBtn = document.getElementById('makeOfferBtn');
    const paymentModal = document.getElementById('paymentModal');
    const closePaymentModal = document.getElementById('closePaymentModal');
    const paymentForm = document.getElementById('paymentForm');
    
    if (makeOfferBtn) {
        makeOfferBtn.addEventListener('click', () => {
            if (!isAuthenticated()) {
                showToast('Please login to make an offer', 'warning');
                setTimeout(() => window.location.href = 'login.html', 1000);
                return;
            }
            
            const currentUser = JSON.parse(localStorage.getItem('user'));
            if (currentUser && currentUser.role !== 'BUYER') {
                showToast('Only Buyers can make offers', 'error');
                return;
            }
            
            // Set deposit amount to the exact property price (non-changeable)
            document.getElementById('depositAmount').value = currentProperty.price;
            
            paymentModal.classList.remove('hidden');
        });
    }
    
    closePaymentModal.addEventListener('click', () => {
        paymentModal.classList.add('hidden');
    });
    
    paymentForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const depositAmount = document.getElementById('depositAmount').value;
        const paymentToken = document.getElementById('paymentToken').value;
        const submitBtn = document.getElementById('submitPaymentBtn');
        
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin mr-2"></i>Processing...';
        
        try {
            const response = await fetch(`${API_BASE_URL}/api/payments/deposit`, {
                method: 'POST',
                headers: getAuthHeaders(),
                body: JSON.stringify({
                    propertyId: currentProperty.id,
                    amount: parseFloat(depositAmount),
                    paymentMethodToken: paymentToken
                })
            });
            
            const result = await response.text();
            
            if (response.ok) {
                showToast('Payment processed successfully!', 'success');
                paymentModal.classList.add('hidden');
                paymentForm.reset();
                // Reload property to show updated status
                setTimeout(() => loadPropertyDetails(), 1000);
            } else {
                throw new Error(result || 'Payment failed');
            }
        } catch (error) {
            console.error('Payment error:', error);
            const alertDiv = document.getElementById('paymentAlert');
            alertDiv.className = 'mb-4 p-4 rounded-lg bg-red-100 text-red-800 border border-red-200';
            alertDiv.innerHTML = `<i class="fas fa-exclamation-circle mr-2"></i>${error.message}`;
            alertDiv.classList.remove('hidden');
        } finally {
            submitBtn.disabled = false;
            submitBtn.innerHTML = '<i class="fas fa-dollar-sign mr-2"></i>Submit Offer';
        }
    });
}

// Initialize page
document.addEventListener('DOMContentLoaded', () => {
    loadPropertyDetails();
    // setupBookingModal and setupPaymentModal are now called conditionally in displayPropertyDetails
});

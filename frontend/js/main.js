// Main page functionality

// Load featured properties
async function loadFeaturedProperties() {
    try {
        const response = await fetch(`${API_BASE_URL}/api/properties/search`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({})
        });
        
        if (response.ok) {
            const properties = await response.json();
            displayFeaturedProperties(properties.slice(0, 6)); // Show first 6
        } else {
            throw new Error('Failed to load properties');
        }
    } catch (error) {
        console.error('Error loading properties:', error);
        document.getElementById('featuredProperties').innerHTML = `
            <div class="col-span-3 text-center py-12">
                <i class="fas fa-exclamation-circle text-4xl text-red-500"></i>
                <p class="mt-4 text-gray-600">Failed to load properties. Please try again later.</p>
            </div>
        `;
    }
}

// Display featured properties
function displayFeaturedProperties(properties) {
    const container = document.getElementById('featuredProperties');
    
    if (properties.length === 0) {
        container.innerHTML = `
            <div class="col-span-3 text-center py-12">
                <i class="fas fa-home text-4xl text-gray-400"></i>
                <p class="mt-4 text-gray-600">No properties available at the moment.</p>
            </div>
        `;
        return;
    }
    
    container.innerHTML = properties.map(property => {
        const images = property.imageUrls && property.imageUrls.length > 0 
            ? property.imageUrls 
            : [property.mainImageUrl || 'https://via.placeholder.com/400x300?text=Property+Image'];
        
        return `
        <div class="bg-white rounded-lg shadow-lg overflow-hidden hover:shadow-xl transition transform hover:-translate-y-1">
            <div class="relative h-48 bg-gray-300 property-image-container" data-images='${JSON.stringify(images)}'>
                <img src="${images[0]}" 
                     alt="${property.title}" 
                     class="w-full h-full object-cover property-main-image"
                     onerror="this.src='https://via.placeholder.com/400x300?text=No+Image'">
                <div class="absolute top-4 right-4">
                    <span class="px-3 py-1 rounded-full text-white text-sm font-semibold ${getStatusColor(property.status)}">
                        ${property.status.replace('_', ' ')}
                    </span>
                </div>
                ${images.length > 1 ? `
                <div class="absolute bottom-2 left-1/2 transform -translate-x-1/2 flex space-x-1">
                    ${images.map((_, index) => `<div class="w-2 h-2 rounded-full bg-white opacity-50 image-indicator" data-index="${index}"></div>`).join('')}
                </div>
                ` : ''}
            </div>
            <div class="p-6">
                <h3 class="text-xl font-bold text-gray-800 mb-2">${property.title}</h3>
                <p class="text-gray-600 mb-4 flex items-center">
                    <i class="fas fa-map-marker-alt mr-2"></i>
                    ${property.locationAddress}
                </p>
                <div class="flex justify-between items-center mb-4">
                    <div class="flex space-x-4 text-gray-600">
                        <span><i class="fas fa-bed mr-1"></i>${property.bedrooms}</span>
                        <span><i class="fas fa-bath mr-1"></i>${property.bathrooms}</span>
                        <span><i class="fas fa-ruler-combined mr-1"></i>${property.squareFootage} sq ft</span>
                    </div>
                </div>
                <div class="flex justify-between items-center">
                    <span class="text-2xl font-bold text-blue-600">${formatCurrency(property.price)}</span>
                    <a href="property-detail.html?id=${property.id}" 
                       class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition">
                        View Details
                    </a>
                </div>
            </div>
        </div>
        `;
    }).join('');
    
    // Setup auto-scroll on hover
    setupImageCarousels();
}

// Handle quick search form
document.getElementById('quickSearchForm')?.addEventListener('submit', (e) => {
    e.preventDefault();
    
    const searchText = document.getElementById('searchText').value;
    const bedrooms = document.getElementById('searchBedrooms').value;
    const maxPrice = document.getElementById('searchMaxPrice').value;
    
    // Build query string
    const params = new URLSearchParams();
    if (searchText) params.append('searchText', searchText);
    if (bedrooms) params.append('bedrooms', bedrooms);
    if (maxPrice) params.append('maxPrice', maxPrice);
    
    // Redirect to properties page with search params
    window.location.href = `properties.html?${params.toString()}`;
});

// Setup image carousel auto-scroll on hover
function setupImageCarousels() {
    const containers = document.querySelectorAll('.property-image-container');
    
    containers.forEach(container => {
        const images = JSON.parse(container.dataset.images || '[]');
        if (images.length <= 1) return; // Skip if only one image
        
        const img = container.querySelector('.property-main-image');
        const indicators = container.querySelectorAll('.image-indicator');
        let currentIndex = 0;
        let intervalId = null;
        
        // Update image and indicators with fade effect
        function updateImage(index) {
            currentIndex = index;
            
            // Fade out
            img.style.opacity = '0';
            
            // Change image after fade out
            setTimeout(() => {
                img.src = images[index];
                // Fade in
                img.style.opacity = '1';
            }, 150);
            
            // Update indicators
            indicators.forEach((indicator, i) => {
                if (i === index) {
                    indicator.classList.remove('opacity-50');
                    indicator.classList.add('opacity-100');
                } else {
                    indicator.classList.remove('opacity-100');
                    indicator.classList.add('opacity-50');
                }
            });
        }
        
        // Start auto-scroll
        function startAutoScroll() {
            intervalId = setInterval(() => {
                currentIndex = (currentIndex + 1) % images.length;
                updateImage(currentIndex);
            }, 1000); // Change image every 1 second
        }
        
        // Stop auto-scroll
        function stopAutoScroll() {
            if (intervalId) {
                clearInterval(intervalId);
                intervalId = null;
            }
            // Reset to first image
            updateImage(0);
        }
        
        // Add hover listeners
        container.addEventListener('mouseenter', startAutoScroll);
        container.addEventListener('mouseleave', stopAutoScroll);
    });
}

// Initialize page
document.addEventListener('DOMContentLoaded', () => {
    loadFeaturedProperties();
});

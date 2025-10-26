// Properties page functionality

let allProperties = [];
let currentSort = 'newest';

// Load properties with search criteria
async function loadProperties() {
    try {
        // Get URL parameters
        const urlParams = new URLSearchParams(window.location.search);
        
        // Build search criteria
        const criteria = {};
        if (urlParams.get('searchText')) criteria.searchText = urlParams.get('searchText');
        if (urlParams.get('bedrooms')) criteria.bedrooms = parseInt(urlParams.get('bedrooms'));
        if (urlParams.get('maxPrice')) criteria.maxPrice = parseFloat(urlParams.get('maxPrice'));
        
        // Get form values
        const searchText = document.getElementById('searchText').value;
        const bedrooms = document.getElementById('bedrooms').value;
        const bathrooms = document.getElementById('bathrooms').value;
        const maxPrice = document.getElementById('maxPrice').value;
        const minPrice = document.getElementById('minPrice').value;
        const minSquareFootage = document.getElementById('minSquareFootage').value;
        const locationAddress = document.getElementById('locationAddress').value;
        
        if (searchText) criteria.searchText = searchText;
        if (bedrooms) criteria.bedrooms = parseInt(bedrooms);
        if (bathrooms) criteria.bathrooms = parseInt(bathrooms);
        if (maxPrice) criteria.maxPrice = parseFloat(maxPrice);
        if (minPrice) criteria.minPrice = parseFloat(minPrice);
        if (minSquareFootage) criteria.minSquareFootage = parseFloat(minSquareFootage);
        if (locationAddress) criteria.locationAddress = locationAddress;
        
        const response = await fetch(`${API_BASE_URL}/api/properties/search`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(criteria)
        });
        
        if (response.ok) {
            allProperties = await response.json();
            sortAndDisplayProperties();
        } else {
            throw new Error('Failed to load properties');
        }
    } catch (error) {
        console.error('Error loading properties:', error);
        document.getElementById('propertiesGrid').innerHTML = `
            <div class="col-span-3 text-center py-12">
                <i class="fas fa-exclamation-circle text-4xl text-red-500"></i>
                <p class="mt-4 text-gray-600">Failed to load properties. Please try again later.</p>
            </div>
        `;
    }
}

// Sort and display properties
function sortAndDisplayProperties() {
    let sortedProperties = [...allProperties];
    
    switch (currentSort) {
        case 'price-low':
            sortedProperties.sort((a, b) => a.price - b.price);
            break;
        case 'price-high':
            sortedProperties.sort((a, b) => b.price - a.price);
            break;
        case 'bedrooms':
            sortedProperties.sort((a, b) => b.bedrooms - a.bedrooms);
            break;
        case 'newest':
        default:
            sortedProperties.sort((a, b) => new Date(b.datePosted) - new Date(a.datePosted));
            break;
    }
    
    displayProperties(sortedProperties);
}

// Display properties
function displayProperties(properties) {
    const container = document.getElementById('propertiesGrid');
    const resultsCount = document.getElementById('resultsCount');
    
    resultsCount.textContent = `${properties.length} Properties Found`;
    
    if (properties.length === 0) {
        container.innerHTML = `
            <div class="col-span-3 text-center py-12">
                <i class="fas fa-search text-4xl text-gray-400"></i>
                <p class="mt-4 text-gray-600">No properties match your search criteria.</p>
                <button onclick="window.location.href='properties.html'" 
                        class="mt-4 bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition">
                    Clear Filters
                </button>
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
                <h3 class="text-xl font-bold text-gray-800 mb-2 truncate">${property.title}</h3>
                <p class="text-gray-600 mb-4 flex items-center truncate">
                    <i class="fas fa-map-marker-alt mr-2"></i>
                    ${property.locationAddress}
                </p>
                <div class="flex justify-between items-center mb-4 text-sm">
                    <div class="flex space-x-3 text-gray-600">
                        <span><i class="fas fa-bed mr-1"></i>${property.bedrooms}</span>
                        <span><i class="fas fa-bath mr-1"></i>${property.bathrooms}</span>
                        <span><i class="fas fa-ruler-combined mr-1"></i>${property.squareFootage}</span>
                    </div>
                </div>
                <div class="flex justify-between items-center">
                    <span class="text-2xl font-bold text-blue-600">${formatCurrency(property.price)}</span>
                    <a href="property-detail.html?id=${property.id}" 
                       class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition text-sm">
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

// Initialize page
document.addEventListener('DOMContentLoaded', () => {
    loadProperties();
    
    // Search form handler
    document.getElementById('searchForm').addEventListener('submit', (e) => {
        e.preventDefault();
        loadProperties();
    });
    
    // Sort handler
    document.getElementById('sortBy').addEventListener('change', (e) => {
        currentSort = e.target.value;
        sortAndDisplayProperties();
    });
    
    // Advanced filters toggle
    document.getElementById('advancedFiltersBtn').addEventListener('click', () => {
        const advancedFilters = document.getElementById('advancedFilters');
        advancedFilters.classList.toggle('hidden');
    });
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

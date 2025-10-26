# ApartmentHub Frontend

A modern, responsive frontend for the Apartment Sales System built with HTML, Tailwind CSS, and vanilla JavaScript.

## Features

### 🏠 Landing Page (index.html)
- Hero section with quick search
- Featured properties showcase
- Features section highlighting platform benefits
- About section
- Contact information
- Responsive navigation

### 🔐 Authentication
- **Login Page** (login.html) - User authentication with JWT
- **Register Page** (register.html) - New user registration with role selection (Buyer, Seller, Agent)

### 🏘️ Property Management
- **Properties Page** (properties.html)
  - Advanced search and filtering
  - Sort by price, bedrooms, date
  - Responsive property grid
  - Real-time search results

- **Property Detail Page** (property-detail.html)
  - Full property information
  - Image gallery
  - Book viewing appointments
  - Make offers/deposits
  - Contact agent information

### 👤 User Dashboard (dashboard.html)
- **Profile Management**
  - Update personal information
  - Delete account

- **My Properties** (Sellers/Agents)
  - Add new property listings
  - Manage existing properties

- **My Bookings** (Buyers)
  - View all viewing appointments
  - Track booking status

- **Property Bookings** (Sellers/Agents)
  - Manage viewing requests
  - Confirm/reschedule/cancel appointments

- **Admin Panel** (Admins only)
  - User management
  - Property approval/management
  - System statistics

## Backend Integration

All pages are fully integrated with the Spring Boot backend API:

### Authentication Endpoints
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login (returns JWT token)
- `GET /api/auth/profile` - Get user profile
- `PUT /api/auth/profile` - Update user profile
- `DELETE /api/auth/profile` - Delete user account

### Property Endpoints
- `POST /api/properties/search` - Search properties with filters
- `GET /api/properties/{id}` - Get property details
- `POST /api/properties` - Create new property (authenticated)
- `PUT /api/properties/{id}` - Update property (owner only)
- `DELETE /api/properties/{id}` - Delete property (owner only)

### Booking Endpoints
- `POST /api/bookings` - Request a viewing (authenticated)
- `GET /api/bookings/my` - Get user's bookings
- `GET /api/bookings/property-bookings` - Get bookings for user's properties
- `PUT /api/bookings/{id}` - Update booking status (property owner)

### Payment Endpoints
- `POST /api/payments/deposit` - Make a deposit/offer (authenticated)

### Admin Endpoints
- `GET /api/admin/users` - Get all users
- `DELETE /api/admin/users/{id}` - Delete user
- `GET /api/admin/properties/all` - Get all properties
- `PUT /api/admin/properties/{id}/status` - Update property status

## Setup Instructions

### 1. Backend Setup
Ensure your Spring Boot backend is running on `http://localhost:8085`

If your backend runs on a different port, update the `API_BASE_URL` in `js/config.js`:
```javascript
const API_BASE_URL = 'http://localhost:YOUR_PORT';
```

### 2. Frontend Setup

#### Option 1: Using Live Server (Recommended)
1. Install the "Live Server" extension in VS Code
2. Right-click on `index.html`
3. Select "Open with Live Server"

#### Option 2: Using Python HTTP Server
```bash
cd frontend
python -m http.server 8000
```
Then open `http://localhost:8000` in your browser

#### Option 3: Using Node.js HTTP Server
```bash
cd frontend
npx http-server -p 8000
```
Then open `http://localhost:8000` in your browser

### 3. CORS Configuration
Ensure your Spring Boot backend has CORS enabled for the frontend URL. Add this to your `SecurityConfig.java`:

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("http://localhost:8000", "http://127.0.0.1:8000"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

And add to your `SecurityFilterChain`:
```java
http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
```

## File Structure

```
frontend/
├── index.html              # Landing page
├── login.html              # Login page
├── register.html           # Registration page
├── properties.html         # Property listings
├── property-detail.html    # Property details
├── dashboard.html          # User dashboard
├── js/
│   ├── config.js          # API configuration & utilities
│   ├── auth.js            # Authentication logic
│   ├── main.js            # Landing page functionality
│   ├── properties.js      # Properties page functionality
│   ├── property-detail.js # Property detail functionality
│   └── dashboard.js       # Dashboard functionality
└── README.md              # This file
```

## User Roles & Permissions

### Buyer
- Search and view properties
- Book viewing appointments
- Make offers/deposits
- View own bookings

### Seller/Agent
- All Buyer permissions
- Create property listings
- Manage own properties
- View and manage bookings for own properties

### Admin
- All permissions
- Manage all users
- Manage all properties
- Approve/reject listings
- View system statistics

## Demo Credentials

Use these credentials to test different user roles:

- **Buyer**: buyer@test.com / password123
- **Seller**: seller@test.com / password123
- **Agent**: agent@test.com / password123
- **Admin**: admin@test.com / password123

*Note: These users need to be created in your database first*

## Features Implemented

✅ Responsive design (mobile, tablet, desktop)
✅ JWT authentication with token storage
✅ Protected routes
✅ Property search with multiple filters
✅ Property details with image display
✅ Booking system with date/time selection
✅ Payment/deposit system
✅ User profile management
✅ Property management for sellers/agents
✅ Booking management for property owners
✅ Admin panel with user & property management
✅ Toast notifications
✅ Loading states
✅ Error handling
✅ Form validation

## Technologies Used

- **HTML5** - Semantic markup
- **Tailwind CSS** - Utility-first CSS framework
- **JavaScript (ES6+)** - Modern JavaScript
- **Font Awesome** - Icons
- **Fetch API** - HTTP requests
- **LocalStorage** - JWT token storage

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Troubleshooting

### CORS Errors
If you see CORS errors in the console:
1. Ensure CORS is properly configured in your Spring Boot backend
2. Check that the backend URL in `config.js` matches your backend server

### Authentication Issues
If login doesn't work:
1. Check that the backend is running
2. Verify the API endpoint URLs
3. Check browser console for errors
4. Ensure JWT token is being stored in localStorage

### Properties Not Loading
1. Verify backend is running on the correct port
2. Check that properties exist in the database
3. Ensure the search endpoint is working

## Future Enhancements

- Image upload functionality
- Real-time notifications
- Chat system between buyers and sellers
- Advanced property comparison
- Saved searches and favorites
- Email notifications
- Payment gateway integration
- Map integration for property locations
- Virtual tours

## Support

For issues or questions, please check:
1. Backend logs for API errors
2. Browser console for frontend errors
3. Network tab for failed requests

---

**Happy House Hunting! 🏠**

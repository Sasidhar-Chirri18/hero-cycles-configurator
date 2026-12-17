// Centralized runtime configuration for Hero Cycles frontend.
// When served by Spring Boot on port 8080, relative '/api' works seamlessly.
// If opened via a separate local static server (e.g. Live Server on 5500), fallback to localhost:8080.
window.HC_CONFIG = {
    API_BASE_URL: (window.location.port === '8080' || !window.location.port)
        ? '/api'
        : 'http://localhost:8080/api'
};

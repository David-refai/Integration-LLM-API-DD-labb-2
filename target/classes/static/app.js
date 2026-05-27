document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('search-form');
    const input = document.getElementById('city-input');
    const loader = document.getElementById('loader');
    const resultsSection = document.getElementById('results-section');
    
    // Elements to populate
    const resultCity = document.getElementById('result-city');
    const resultTemp = document.getElementById('result-temp');
    const resultDesc = document.getElementById('result-desc');
    const weatherIconDisplay = document.getElementById('weather-icon-display');
    const activitiesList = document.getElementById('activities-list');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const city = input.value.trim();
        
        if (!city) {
            showToast('Varning', 'Vänligen ange en stad.', 'error');
            return;
        }

        // UI Reset
        resultsSection.classList.add('hidden');
        loader.classList.remove('hidden');
        activitiesList.innerHTML = '';
        
        showToast('Info', `Hämtar data för ${city}...`, 'info');

        try {
            // Fetch API call to our Spring Boot backend
            const response = await fetch(`/api/recommendations?location=${encodeURIComponent(city)}`);
            
            if (!response.ok) {
                throw new Error(`Server svarade med status: ${response.status}`);
            }

            const data = await response.json();
            
            // Populate Weather Data
            resultCity.textContent = data.city;
            
            if(data.weather) {
                resultTemp.textContent = data.weather.temperature;
                resultDesc.textContent = data.weather.description;
                setWeatherIcon(data.weather.description);
                
                // Check if it's the fallback weather
                if(data.weather.description === 'Soligt' && data.weather.temperature === 20) {
                    showToast('Backend Fallback', 'Externt Väder-API svarade inte, visar standardväder.', 'info');
                }
            }

            // Populate Activities
            if(data.activities && data.activities.length > 0) {
                data.activities.forEach(activity => {
                    // Check if it's the fallback activity
                    if(activity.name.includes("Standardtips")) {
                        showToast('Backend Fallback', 'Externt Aktivitets-API svarade inte, visar standardtips.', 'info');
                    }
                    
                    const card = document.createElement('div');
                    card.className = 'activity-card glass-panel-inner';
                    
                    // Format type string safely
                    const typeStr = activity.type ? activity.type.split('.').pop().replace(/_/g, ' ') : 'Sevärdhet';
                    const addressStr = activity.address ? activity.address : 'Ingen adress tillgänglig';
                    
                    card.innerHTML = `
                        <h4>${activity.name}</h4>
                        <span class="type">${typeStr}</span>
                        <div class="address">
                            <i class="fa-solid fa-map-pin"></i>
                            <span>${addressStr}</span>
                        </div>
                    `;
                    activitiesList.appendChild(card);
                });
                showToast('Klart!', 'Väder och aktiviteter har laddats.', 'success');
            } else {
                activitiesList.innerHTML = '<p>Inga aktiviteter hittades för denna stad.</p>';
                showToast('Info', 'Inga aktiviteter hittades.', 'info');
            }

            // Show results
            loader.classList.add('hidden');
            resultsSection.classList.remove('hidden');

        } catch (error) {
            console.error('Fetch Error:', error);
            loader.classList.add('hidden');
            showToast('Fel vid hämtning', error.message, 'error');
        }
    });

    /**
     * Set font awesome icon based on weather description
     */
    function setWeatherIcon(description) {
        const desc = description.toLowerCase();
        weatherIconDisplay.className = 'fa-solid'; // reset
        
        if (desc.includes('rain') || desc.includes('regn') || desc.includes('drizzle')) {
            weatherIconDisplay.classList.add('fa-cloud-rain');
        } else if (desc.includes('snow') || desc.includes('snö')) {
            weatherIconDisplay.classList.add('fa-snowflake');
        } else if (desc.includes('cloud') || desc.includes('moln') || desc.includes('overcast')) {
            weatherIconDisplay.classList.add('fa-cloud');
        } else if (desc.includes('clear') || desc.includes('klart')) {
            weatherIconDisplay.classList.add('fa-moon'); // Or sun, depending on time. Sticking to simple logic.
        } else {
            weatherIconDisplay.classList.add('fa-sun'); // Default
        }
    }

    /**
     * Create and show a Toast notification
     * @param {string} title - The title of the toast
     * @param {string} message - The body message
     * @param {string} type - 'success', 'error', or 'info'
     */
    function showToast(title, message, type = 'info') {
        const container = document.getElementById('toast-container');
        
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        
        // Pick icon
        let icon = 'fa-circle-info';
        if (type === 'success') icon = 'fa-circle-check';
        if (type === 'error') icon = 'fa-circle-exclamation';

        toast.innerHTML = `
            <i class="fa-solid ${icon}"></i>
            <div class="toast-content">
                <div class="toast-title">${title}</div>
                <div class="toast-message">${message}</div>
            </div>
            <button class="toast-close"><i class="fa-solid fa-xmark"></i></button>
        `;

        container.appendChild(toast);

        // Remove functionality
        const closeBtn = toast.querySelector('.toast-close');
        
        const removeToast = () => {
            toast.style.animation = 'slideOut 0.3s ease forwards';
            setTimeout(() => toast.remove(), 300);
        };

        closeBtn.addEventListener('click', removeToast);
        
        // Auto remove after 5 seconds
        setTimeout(removeToast, 5000);
    }
});

const axios  = require('axios');
const logger = require('./logger');

async function reverseGeocode(lat, lng) {
    const key = process.env.GOOGLE_MAPS_API_KEY;
    if (!key) return `${lat.toFixed(5)}, ${lng.toFixed(5)}`;
    try {
        const { data } = await axios.get(
            `https://maps.googleapis.com/maps/api/geocode/json?latlng=${lat},${lng}&key=${key}`,
            { timeout: 5000 }
        );
        if (data.status === 'OK' && data.results.length > 0)
            return data.results[0].formatted_address;
    } catch (e) { logger.error('Geocode error:', e.message); }
    return `${lat.toFixed(5)}, ${lng.toFixed(5)}`;
}

module.exports = { reverseGeocode };

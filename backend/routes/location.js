const router          = require('express').Router();
const geocodeService  = require('../utils/geocodeService');
const axios           = require('axios');

// GET /api/v1/location/reverse-geocode?lat=x&lng=y
router.get('/reverse-geocode', async (req, res) => {
    const { lat, lng } = req.query;
    if (!lat || !lng) return res.status(400).json({ error: 'lat and lng are required' });
    const address = await geocodeService.reverseGeocode(parseFloat(lat), parseFloat(lng));
    res.json({ address, formattedAddress: address, city: '', country: '' });
});

// GET /api/v1/location/nearby-services?lat=x&lng=y
router.get('/nearby-services', async (req, res) => {
    const { lat, lng } = req.query;
    if (!lat || !lng) return res.status(400).json({ error: 'lat and lng are required' });

    const key = process.env.GOOGLE_MAPS_API_KEY;
    if (!key) return res.json({ hospitals: [], policeStations: [], fireStations: [] });

    const fetchPlaces = async (type) => {
        try {
            const { data } = await axios.get(
                `https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=${lat},${lng}&radius=5000&type=${type}&key=${key}`,
                { timeout: 8000 }
            );
            return (data.results || []).slice(0, 3).map(p => ({
                name:      p.name,
                address:   p.vicinity,
                phone:     '',
                distance:  0,
                latitude:  p.geometry.location.lat,
                longitude: p.geometry.location.lng
            }));
        } catch { return []; }
    };

    const [hospitals, policeStations, fireStations] = await Promise.all([
        fetchPlaces('hospital'),
        fetchPlaces('police'),
        fetchPlaces('fire_station')
    ]);

    res.json({ hospitals, policeStations, fireStations });
});

module.exports = router;

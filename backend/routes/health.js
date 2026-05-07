const router = require('express').Router();

router.get('/', (req, res) => res.json({
    status:  'ok',
    service: 'HazardAlert API',
    version: '1.0.0',
    time:    new Date().toISOString(),
    endpoints: {
        'POST /api/v1/users/register':          'Register device & FCM token',
        'POST /api/v1/alerts/dispatch':         'Dispatch emergency alert',
        'GET  /api/v1/alerts/history/:phone':   'Alert history by phone number',
        'GET  /api/v1/location/reverse-geocode':'Coordinates → address',
        'GET  /api/v1/location/nearby-services':'Nearby hospitals / police / fire'
    }
}));

module.exports = router;

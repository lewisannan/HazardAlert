const router = require('express').Router();
const logger = require('../utils/logger');

// POST /api/v1/users/register
router.post('/register', (req, res) => {
    const { name, phone, fcmToken } = req.body;
    if (!name || !phone)
        return res.status(400).json({ success: false, message: 'name and phone are required' });

    logger.info(`User registered: ${name} (${phone})`);
    res.json({ success: true, userId: `user_${Date.now()}`, message: 'Registration successful' });
});

module.exports = router;

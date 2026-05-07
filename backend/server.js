require('dotenv').config();
const express    = require('express');
const cors       = require('cors');
const helmet     = require('helmet');
const morgan     = require('morgan');
const rateLimit  = require('express-rate-limit');
const mongoose   = require('mongoose');
const logger     = require('./utils/logger');

const app  = express();
const PORT = process.env.PORT || 3000;

// ── Security middleware ──────────────────────────────────────────────────────
app.use(helmet());
app.use(cors({ methods: ['GET','POST','PUT','DELETE'], allowedHeaders: ['Content-Type','X-App-Version'] }));
app.use(express.json({ limit: '10kb' }));
app.use(morgan('combined', { stream: { write: m => logger.info(m.trim()) } }));

// Global rate limit (200 req / 15 min)
app.use('/api/', rateLimit({ windowMs: 15*60*1000, max: 200,
    message: { error: 'Too many requests, please slow down.' } }));

// Strict limit on alert dispatch (5 per 5 min) — prevents spam
app.use('/api/v1/alerts/dispatch', rateLimit({ windowMs: 5*60*1000, max: 5,
    message: { error: 'Alert rate limit exceeded. Wait before sending another.' } }));

// ── Database ─────────────────────────────────────────────────────────────────
mongoose.connect(process.env.MONGODB_URI)
    .then(() => logger.info('✅ MongoDB connected'))
    .catch(err => logger.warn('⚠️  MongoDB unavailable — alerts still dispatch via SMS:', err.message));

// ── Routes ───────────────────────────────────────────────────────────────────
app.use('/api/v1/health',   require('./routes/health'));
app.use('/api/v1/users',    require('./routes/users'));
app.use('/api/v1/alerts',   require('./routes/alerts'));
app.use('/api/v1/location', require('./routes/location'));

app.get('/', (req, res) => res.json({
    name: 'HazardAlert API', version: '1.0.0', status: 'operational', docs: '/api/v1/health'
}));

// ── 404 ──────────────────────────────────────────────────────────────────────
app.use((req, res) => res.status(404).json({ error: 'Route not found' }));

// ── Global error handler ─────────────────────────────────────────────────────
app.use((err, req, res, next) => {
    logger.error('Unhandled error:', err);
    res.status(500).json({
        error: 'Internal server error',
        message: process.env.NODE_ENV === 'development' ? err.message : 'Something went wrong'
    });
});

// ── Start ────────────────────────────────────────────────────────────────────
app.listen(PORT, () => {
    logger.info(`🚀 HazardAlert API running on port ${PORT} [${process.env.NODE_ENV}]`);
});

module.exports = app;

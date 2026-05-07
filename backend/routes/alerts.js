const router         = require('express').Router();
const { body, validationResult } = require('express-validator');
const twilioService  = require('../utils/twilioService');
const emailService   = require('../utils/emailService');
const pushService    = require('../utils/pushService');
const geocodeService = require('../utils/geocodeService');
const Alert          = require('../models/Alert');
const logger         = require('../utils/logger');

// ── POST /api/v1/alerts/dispatch ────────────────────────────────────────────
router.post('/dispatch', [
    body('userName').notEmpty().trim(),
    body('userPhone').notEmpty().trim(),
    body('latitude').isFloat({ min: -90,  max: 90  }),
    body('longitude').isFloat({ min: -180, max: 180 }),
    body('alertType').isIn(['ACCIDENT_AUTO','MANUAL_SOS','FALL_DETECTED','CUSTOM']),
    body('contacts').isArray({ min: 1 })
], async (req, res) => {

    const errors = validationResult(req);
    if (!errors.isEmpty())
        return res.status(400).json({ error: 'Validation failed', details: errors.array() });

    const { userName, userPhone, latitude, longitude,
            address, alertType, impactForce, timestamp,
            contacts, fcmToken } = req.body;

    logger.info(`🚨 ${alertType} — ${userName} @ ${latitude},${longitude}`);

    let smsDelivered   = 0;
    let emailsDelivered = 0;
    let alertId        = null;

    try {
        // 1. Resolve address if missing
        const resolvedAddress = (address && address.trim())
            ? address
            : await geocodeService.reverseGeocode(latitude, longitude);

        // 2. Build message content
        const mapsUrl  = `https://maps.google.com/?q=${latitude},${longitude}`;
        const timeStr  = new Date(timestamp || Date.now()).toLocaleString('en-KE', {
            timeZone: 'Africa/Nairobi', dateStyle: 'medium', timeStyle: 'short'
        });
        const typeLabel = alertType === 'MANUAL_SOS' ? 'pressed SOS' : 'may have been in an accident';

        const smsBody = [
            `🚨 EMERGENCY ALERT 🚨`,
            `${userName} ${typeLabel}.`,
            `📍 ${resolvedAddress}`,
            `🗺️ ${mapsUrl}`,
            `📞 Call them: ${userPhone}`,
            `⏰ ${timeStr}`,
            `— HazardAlert`
        ].join('\n');

        const emailHtml = buildEmailHtml(
            userName, userPhone, resolvedAddress,
            latitude, longitude, mapsUrl, timeStr,
            alertType, impactForce
        );

        // 3. Dispatch to each contact
        await Promise.allSettled(contacts.map(async (c) => {
            if (c.notifyViaSms  && c.phone) { if (await twilioService.sendSms(c.phone, smsBody))     smsDelivered++;    }
            if (c.notifyViaEmail && c.email) { if (await emailService.sendAlert(c.email, c.name, `🚨 Emergency: ${userName} needs help`, emailHtml)) emailsDelivered++; }
        }));

        // 4. Push confirmation back to user's device
        if (fcmToken) {
            await pushService.sendPush(fcmToken, {
                title: '✅ Alert Dispatched',
                body:  `Sent to ${smsDelivered} contact${smsDelivered !== 1 ? 's' : ''}`,
                data:  { type: 'ALERT_CONFIRMATION' }
            });
        }

        // 5. Persist to MongoDB (non-critical)
        try {
            const saved = await new Alert({
                userName, userPhone, latitude, longitude,
                address: resolvedAddress, alertType,
                impactForce: impactForce || 0,
                contactsCount: contacts.length,
                smsDelivered, emailsDelivered,
                triggeredAt: new Date(timestamp || Date.now())
            }).save();
            alertId = saved._id.toString();
        } catch (dbErr) { logger.warn('DB save failed (non-critical):', dbErr.message); }

        logger.info(`✅ Dispatched — SMS: ${smsDelivered}, Email: ${emailsDelivered}`);

        return res.json({
            success: true,
            alertId: alertId || `tmp_${Date.now()}`,
            message: `Alert sent to ${smsDelivered} via SMS, ${emailsDelivered} via email`,
            smsDelivered,
            emailsDelivered,
            timestamp: Date.now()
        });

    } catch (err) {
        logger.error('Dispatch error:', err);
        return res.status(500).json({
            success: false,
            alertId: null,
            message: 'Server error during dispatch',
            smsDelivered,
            emailsDelivered,
            timestamp: Date.now()
        });
    }
});

// ── GET /api/v1/alerts/history/:phone ───────────────────────────────────────
router.get('/history/:phone', async (req, res) => {
    try {
        const alerts = await Alert
            .find({ userPhone: req.params.phone })
            .sort({ triggeredAt: -1 })
            .limit(50);
        res.json({ success: true, alerts });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// ── Email HTML builder ───────────────────────────────────────────────────────
function buildEmailHtml(name, phone, address, lat, lng, mapsUrl, time, type, force) {
    const typeLabel = type === 'MANUAL_SOS' ? 'manually activated SOS' : 'been in a possible accident';
    return `<!DOCTYPE html>
<html>
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"></head>
<body style="font-family:Arial,sans-serif;background:#111;margin:0;padding:20px">
  <div style="max-width:600px;margin:0 auto;background:#1a1a1a;border-radius:12px;overflow:hidden">
    <div style="background:#c00;color:#fff;padding:24px;text-align:center">
      <h1 style="margin:0;font-size:26px">🚨 EMERGENCY ALERT</h1>
      <p style="margin:6px 0 0;opacity:.85">Sent automatically by HazardAlert</p>
    </div>
    <div style="padding:24px;color:#eee">
      <p style="font-size:17px"><strong>${name}</strong> may have ${typeLabel}.</p>
      <div style="background:#2a0000;border-left:4px solid #f30707;padding:14px;border-radius:4px;margin:16px 0">
        <p style="margin:0 0 6px;color:#ff6666"><strong>📍 Last Known Location</strong></p>
        <p style="margin:0">${address}</p>
        <p style="margin:4px 0 0;font-size:12px;color:#aaa">${lat.toFixed(6)}, ${lng.toFixed(6)}</p>
        ${force > 0 ? `<p style="margin:4px 0 0;font-size:12px;color:#aaa">Impact force: ${force.toFixed(1)} m/s²</p>` : ''}
      </div>
      <div style="text-align:center;margin:20px 0">
        <a href="${mapsUrl}" style="background:#1565C0;color:#fff;padding:13px 28px;text-decoration:none;border-radius:8px;font-weight:bold;display:inline-block">
          📍 Open in Google Maps
        </a>
      </div>
      <div style="background:#222;padding:14px;border-radius:8px">
        <p style="margin:0 0 6px;color:#aaa;font-size:13px">Contact</p>
        <p style="margin:0;font-size:16px">📞 <a href="tel:${phone}" style="color:#6fb3ff">${phone}</a></p>
        <p style="margin:4px 0 0;font-size:12px;color:#888">⏰ ${time}</p>
      </div>
    </div>
    <div style="background:#111;padding:14px;text-align:center">
      <p style="margin:0;color:#555;font-size:12px">HazardAlert — Road Safety App</p>
    </div>
  </div>
</body>
</html>`;
}

module.exports = router;

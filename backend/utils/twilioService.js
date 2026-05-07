const twilio = require('twilio');
const logger = require('./logger');

let client = null;

function getClient() {
    if (!client && process.env.TWILIO_ACCOUNT_SID && process.env.TWILIO_AUTH_TOKEN) {
        client = twilio(process.env.TWILIO_ACCOUNT_SID, process.env.TWILIO_AUTH_TOKEN);
    }
    return client;
}

/**
 * Send SMS via Twilio.
 * Handles Kenyan numbers (07xx → +2547xx) automatically.
 */
async function sendSms(to, body) {
    const c = getClient();
    if (!c) { logger.warn(`SMS skipped (Twilio not configured) → ${to}`); return false; }

    try {
        const msg = await c.messages.create({
            body: body.substring(0, 1600),
            from: process.env.TWILIO_PHONE_NUMBER,
            to:   formatPhone(to)
        });
        logger.info(`✅ SMS sent → ${to} | SID: ${msg.sid}`);
        return true;
    } catch (err) {
        logger.error(`❌ SMS failed → ${to}: ${err.message}`);
        return false;
    }
}

function formatPhone(phone) {
    const d = phone.replace(/\D/g, '');
    if (d.startsWith('07')  && d.length === 10) return '+254' + d.slice(1);
    if (d.startsWith('7')   && d.length === 9)  return '+254' + d;
    if (d.startsWith('254') && d.length === 12) return '+' + d;
    return phone.startsWith('+') ? phone : '+' + d;
}

module.exports = { sendSms };

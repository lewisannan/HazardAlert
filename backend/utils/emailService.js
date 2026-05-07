const sgMail = require('@sendgrid/mail');
const logger  = require('./logger');

if (process.env.SENDGRID_API_KEY) sgMail.setApiKey(process.env.SENDGRID_API_KEY);

async function sendAlert(toEmail, toName, subject, html) {
    if (!process.env.SENDGRID_API_KEY) {
        logger.warn('Email skipped (SendGrid not configured)');
        return false;
    }
    try {
        await sgMail.send({
            to:   { email: toEmail, name: toName },
            from: { email: process.env.SENDGRID_FROM_EMAIL, name: process.env.SENDGRID_FROM_NAME || 'HazardAlert' },
            subject,
            html
        });
        logger.info(`✅ Email sent → ${toEmail}`);
        return true;
    } catch (err) {
        logger.error(`❌ Email failed → ${toEmail}: ${err.message}`);
        return false;
    }
}

module.exports = { sendAlert };

const admin  = require('firebase-admin');
const logger = require('./logger');

let ready = false;

function init() {
    if (ready || !process.env.FIREBASE_PROJECT_ID) return;
    try {
        admin.initializeApp({
            credential: admin.credential.cert({
                projectId:   process.env.FIREBASE_PROJECT_ID,
                privateKey:  process.env.FIREBASE_PRIVATE_KEY?.replace(/\\n/g, '\n'),
                clientEmail: process.env.FIREBASE_CLIENT_EMAIL
            })
        });
        ready = true;
        logger.info('Firebase Admin initialised');
    } catch (e) { logger.error('Firebase init failed:', e.message); }
}

async function sendPush(token, { title, body, data = {} }) {
    init();
    if (!ready || !token) return false;
    try {
        await admin.messaging().send({
            token,
            notification: { title, body },
            data: Object.fromEntries(Object.entries(data).map(([k, v]) => [k, String(v)])),
            android: { priority: 'high', notification: { channelId: 'channel_alert' } }
        });
        logger.info('✅ Push notification sent');
        return true;
    } catch (e) { logger.error('Push failed:', e.message); return false; }
}

module.exports = { sendPush };

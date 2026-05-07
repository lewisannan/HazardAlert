const mongoose = require('mongoose');

const alertSchema = new mongoose.Schema({
    userName:       { type: String, required: true },
    userPhone:      { type: String, required: true },
    latitude:       { type: Number, required: true },
    longitude:      { type: Number, required: true },
    address:        { type: String, default: '' },
    alertType:      { type: String, enum: ['ACCIDENT_AUTO','MANUAL_SOS','FALL_DETECTED','CUSTOM'], required: true },
    impactForce:    { type: Number, default: 0 },
    contactsCount:  { type: Number, default: 0 },
    smsDelivered:   { type: Number, default: 0 },
    emailsDelivered:{ type: Number, default: 0 },
    dispatchResults:{ type: Array,  default: [] },
    triggeredAt:    { type: Date,   default: Date.now },
    createdAt:      { type: Date,   default: Date.now }
});

alertSchema.index({ userPhone: 1, triggeredAt: -1 });
module.exports = mongoose.model('Alert', alertSchema);

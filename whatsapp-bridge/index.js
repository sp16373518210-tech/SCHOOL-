'use strict';

const express = require('express');
const cors = require('cors');
const pino = require('pino');
const QRCode = require('qrcode');
const fs = require('fs');
const path = require('path');
const {
  default: makeWASocket,
  DisconnectReason,
  useMultiFileAuthState,
  fetchLatestBaileysVersion
} = require('@whiskeysockets/baileys');

const PORT = process.env.PORT || 3001;
const API_KEY = process.env.BRIDGE_API_KEY || 'change-me-secret-key';
const AUTH_DIR = path.join(__dirname, 'baileys_auth_info');

const app = express();
app.use(cors());
app.use(express.json());

let sock = null;
let connected = false;
let connectedPhone = '';
let latestQrDataUrl = '';
let statusMessage = 'Initializing...';

function authMiddleware(req, res, next) {
  const key = req.headers['x-api-key'];
  if (!API_KEY || key === API_KEY) return next();
  return res.status(401).json({ error: 'Unauthorized x-api-key' });
}

function normalizeJid(phone) {
  const digits = String(phone || '').replace(/\D/g, '');
  const normalized = digits.length === 10 ? `91${digits}` : digits;
  return `${normalized}@s.whatsapp.net`;
}

async function startWhatsApp() {
  const { state, saveCreds } = await useMultiFileAuthState(AUTH_DIR);
  const { version } = await fetchLatestBaileysVersion();

  sock = makeWASocket({
    version,
    logger: pino({ level: 'silent' }),
    auth: state,
    printQRInTerminal: true
  });

  sock.ev.on('creds.update', saveCreds);

  sock.ev.on('connection.update', async (update) => {
    const { connection, lastDisconnect, qr } = update;
    if (qr) {
      latestQrDataUrl = await QRCode.toDataURL(qr);
      statusMessage = 'Scan QR or request 8-digit pairing code';
    }
    if (connection === 'open') {
      connected = true;
      latestQrDataUrl = '';
      connectedPhone = sock?.user?.id?.split(':')[0] || '';
      statusMessage = 'Connected';
      console.log('[WhatsApp Bridge] Connected as:', connectedPhone);
    } else if (connection === 'close') {
      connected = false;
      const code = lastDisconnect?.error?.output?.statusCode;
      const shouldReconnect = code !== DisconnectReason.loggedOut;
      statusMessage = shouldReconnect ? 'Reconnecting...' : 'Logged out';
      if (shouldReconnect) {
        setTimeout(startWhatsApp, 4000);
      }
    }
  });
}

app.get('/status', authMiddleware, (req, res) => {
  res.json({
    online: true,
    connected,
    phone: connectedPhone,
    qr: latestQrDataUrl,
    status: statusMessage
  });
});

app.post('/pair-code', authMiddleware, async (req, res) => {
  try {
    if (!sock) return res.status(503).json({ error: 'Socket not ready' });
    const phone = String(req.body?.phone || '').replace(/\D/g, '');
    if (phone.length < 10) return res.status(400).json({ error: 'Valid phone required' });
    const formatted = phone.length === 10 ? `91${phone}` : phone;
    const code = await sock.requestPairingCode(formatted);
    res.json({ code });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.post('/disconnect', authMiddleware, async (req, res) => {
  try {
    if (sock) await sock.logout().catch(() => {});
    if (fs.existsSync(AUTH_DIR)) fs.rmSync(AUTH_DIR, { recursive: true, force: true });
    connected = false;
    connectedPhone = '';
    latestQrDataUrl = '';
    statusMessage = 'Disconnected';
    setTimeout(startWhatsApp, 1500);
    res.json({ ok: true });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// STRICT PURPOSE 1: 4-Digit Login OTP
app.post('/send-otp', authMiddleware, async (req, res) => {
  try {
    if (!connected || !sock) return res.status(503).json({ error: 'WhatsApp not linked' });
    const { phone, otp, schoolName } = req.body || {};
    if (!phone || !/^\d{4}$/.test(String(otp))) {
      return res.status(400).json({ error: 'Phone and 4-digit OTP required' });
    }
    const text = `*${schoolName || 'SCHOOL APPLICATION'}*\nYour 4-digit login OTP is: *${otp}*\nValid for 5 minutes. Do not share this code.`;
    await sock.sendMessage(normalizeJid(phone), { text });
    res.json({ ok: true });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// STRICT PURPOSE 2: English Admission Welcome Message
app.post('/send-welcome', authMiddleware, async (req, res) => {
  try {
    if (!connected || !sock) return res.status(503).json({ error: 'WhatsApp not linked' });
    const { phone, message } = req.body || {};
    if (!phone || !message) {
      return res.status(400).json({ error: 'Phone and welcome message required' });
    }
    await sock.sendMessage(normalizeJid(phone), { text: String(message) });
    res.json({ ok: true });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

app.listen(PORT, () => {
  console.log(`[WhatsApp Bridge] Listening on port ${PORT}`);
  startWhatsApp().catch((err) => console.error('[WhatsApp Bridge] Init error:', err));
});

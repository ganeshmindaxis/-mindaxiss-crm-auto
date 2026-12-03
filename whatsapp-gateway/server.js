const express = require('express');
const cors = require('cors');
const QRCode = require('qrcode');
const qrcodeTerminal = require('qrcode-terminal');
const { default: makeWASocket, DisconnectReason, useMultiFileAuthState, fetchLatestBaileysVersion } = require('@whiskeysockets/baileys');
const pino = require('pino');
const path = require('path');
const fs = require('fs');
const { useTiDBAuthState } = require('./tidbAuthState');

// Prevent unhandled rejections/exceptions from killing the background gateway
process.on('uncaughtException', (err) => {
  console.error('[WhatsApp Web Gateway] Uncaught exception (kept alive):', err?.message || err);
});
process.on('unhandledRejection', (reason) => {
  console.error('[WhatsApp Web Gateway] Unhandled rejection (kept alive):', reason?.message || reason);
});

const app = express();
app.use(cors());
app.use(express.json());

const PORT = Number(process.env.GATEWAY_PORT || 3001);
const SESSION_DIR = path.join(__dirname, 'auth_info');

let sock = null;
let currentQr = null;
let connectionStatus = 'DISCONNECTED'; // 'DISCONNECTED' | 'CONNECTING' | 'SCAN_QR' | 'CONNECTED'
let connectedPhone = null;
let lastError = null;
let clearAuthSessionFn = null;
let isStarting = false;
let isLoggedOut = false;
let reconnectTimer = null;

function scheduleReconnect(delayMs) {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
  }
  reconnectTimer = setTimeout(() => {
    reconnectTimer = null;
    startWhatsApp();
  }, delayMs);
}

async function startWhatsApp() {
  if (isStarting) return;
  isStarting = true;
  try {
    isLoggedOut = false;
    connectionStatus = 'CONNECTING';

    if (sock) {
      try {
        sock.ev.removeAllListeners();
        sock.end(undefined);
      } catch (e) {}
      sock = null;
    }

    let state, saveCreds;
    try {
      const tidbAuth = await useTiDBAuthState('mindaxiss_primary');
      state = tidbAuth.state;
      saveCreds = tidbAuth.saveCreds;
      clearAuthSessionFn = tidbAuth.clearSession;
      console.log('[WhatsApp Web Gateway] Loaded persistent session store from TiDB Cloud.');
    } catch (dbErr) {
      console.warn('[WhatsApp Web Gateway] TiDB Auth unavailable, falling back to local file store:', dbErr.message);
      const fileAuth = await useMultiFileAuthState(SESSION_DIR);
      state = fileAuth.state;
      saveCreds = fileAuth.saveCreds;
      clearAuthSessionFn = async () => {
        if (fs.existsSync(SESSION_DIR)) {
          fs.rmSync(SESSION_DIR, { recursive: true, force: true });
        }
      };
    }

    let version;
    try {
      const latest = await fetchLatestBaileysVersion();
      version = latest.version;
      console.log('[WhatsApp Web Gateway] Using WA Web version:', version);
    } catch (verErr) {
      console.warn('[WhatsApp Web Gateway] Could not fetch latest WA version, using default:', verErr.message);
    }

    sock = makeWASocket({
      auth: state,
      ...(version ? { version } : {}),
      printQRInTerminal: false,
      logger: pino({ level: 'silent' }),
      browser: ['MindAxiss', 'Chrome', '120.0.0'],
      connectTimeoutMs: 30000,
      keepAliveIntervalMs: 25000,
      syncFullHistory: false
    });

    sock.ev.on('creds.update', async () => {
      try {
        await saveCreds();
      } catch (e) {
        console.error('[WhatsApp Web Gateway] saveCreds error:', e.message);
      }
    });

    sock.ev.on('connection.update', async (update) => {
      const { connection, lastDisconnect, qr } = update;

      if (qr) {
        currentQr = qr;
        connectionStatus = 'SCAN_QR';
        lastError = null;
        console.log('\n[WhatsApp Web Gateway] SCAN THIS QR CODE WITH WHATSAPP:');
        try {
          qrcodeTerminal.generate(qr, { small: true });
        } catch (e) {}
      }

      if (connection === 'close') {
        const statusCode = (lastDisconnect?.error)?.output?.statusCode;
        const reasonMsg = lastDisconnect?.error?.message || ('code_' + statusCode);
        const loggedOutNow = statusCode === DisconnectReason.loggedOut;
        lastError = reasonMsg;
        console.log('[WhatsApp Web Gateway] Connection closed. Reason:', statusCode, reasonMsg);
        connectionStatus = 'DISCONNECTED';
        currentQr = null;
        connectedPhone = null;

        if (loggedOutNow) {
          isLoggedOut = true;
          if (clearAuthSessionFn) {
            await clearAuthSessionFn().catch(() => {});
          }
          if (fs.existsSync(SESSION_DIR)) {
            fs.rmSync(SESSION_DIR, { recursive: true, force: true });
          }
          scheduleReconnect(2000);
        } else if (statusCode === 440) {
          // Connection replaced (wait slightly longer before reconnecting)
          scheduleReconnect(8000);
        } else {
          scheduleReconnect(3000);
        }
      } else if (connection === 'open') {
        console.log('[WhatsApp Web Gateway] CONNECTED successfully!');
        connectionStatus = 'CONNECTED';
        currentQr = null;
        lastError = null;
        connectedPhone = sock?.user?.id?.split(':')[0] || 'Unknown';
        console.log(`[WhatsApp Web Gateway] Active WhatsApp number: +${connectedPhone}`);
      }
    });

    sock.ev.on('messages.upsert', async ({ messages, type }) => {
      if (type === 'notify') {
        for (const msg of messages) {
          if (!msg.key.fromMe && msg.message) {
            const from = msg.key.remoteJid;
            const text = msg.message.conversation || msg.message.extendedTextMessage?.text || '';
            console.log(`[WhatsApp Web Gateway] Incoming message from ${from}: ${text}`);
          }
        }
      }
    });
  } catch (err) {
    console.error('[WhatsApp Web Gateway] Init error:', err);
    lastError = err?.message || 'Init error';
    connectionStatus = 'DISCONNECTED';
    scheduleReconnect(5000);
  } finally {
    isStarting = false;
  }
}

// Self-healing watchdog: if disconnected for any reason, automatically retry every 30s
setInterval(() => {
  if (connectionStatus === 'DISCONNECTED' && !isStarting && !reconnectTimer && !isLoggedOut) {
    console.log('[WhatsApp Web Gateway] Watchdog detected DISCONNECTED state, reconnecting...');
    startWhatsApp();
  }
}, 30000);

// 1. Status & QR endpoint
app.get('/status', async (req, res) => {
  let qrDataUrl = null;
  if (currentQr) {
    try {
      qrDataUrl = await QRCode.toDataURL(currentQr);
    } catch (e) {
      console.error('Error generating QR data URL:', e);
    }
  }

  res.json({
    status: connectionStatus,
    phone: connectedPhone,
    qr: qrDataUrl,
    rawQr: currentQr,
    lastError,
    timestamp: new Date().toISOString()
  });
});

// 2. Send Message endpoint
app.post('/send', async (req, res) => {
  const { phone, message } = req.body;

  if (!phone || !message) {
    return res.status(400).json({ success: false, error: 'Phone and message are required' });
  }

  if (connectionStatus !== 'CONNECTED' || !sock) {
    return res.status(503).json({
      success: false,
      error: 'WhatsApp Web is not connected. Please scan the QR code first.',
      status: connectionStatus
    });
  }

  try {
    let cleanPhone = phone.replace(/[^0-9]/g, '');
    if (cleanPhone.length === 11 && cleanPhone.startsWith('0')) {
      cleanPhone = '91' + cleanPhone.substring(1);
    } else if (cleanPhone.length === 10) {
      cleanPhone = '91' + cleanPhone; // India country code default
    }
    const jid = `${cleanPhone}@s.whatsapp.net`;

    const result = await sock.sendMessage(jid, { text: message });
    console.log(`[WhatsApp Web Gateway] Message successfully sent to ${cleanPhone}`);
    res.json({
      success: true,
      messageId: result.key.id,
      to: cleanPhone,
      timestamp: new Date().toISOString()
    });
  } catch (err) {
    console.error('[WhatsApp Web Gateway] Send error:', err);
    res.status(500).json({ success: false, error: err.message });
  }
});

// 3. Logout endpoint
app.post('/logout', async (req, res) => {
  try {
    isLoggedOut = true;
    if (sock) {
      await sock.logout().catch(() => {});
    }
    if (clearAuthSessionFn) {
      await clearAuthSessionFn().catch(() => {});
    }
    if (fs.existsSync(SESSION_DIR)) {
      fs.rmSync(SESSION_DIR, { recursive: true, force: true });
    }
    connectionStatus = 'DISCONNECTED';
    currentQr = null;
    connectedPhone = null;
    scheduleReconnect(2000);
    res.json({ success: true, message: 'Logged out successfully' });
  } catch (e) {
    res.status(500).json({ success: false, error: e.message });
  }
});

app.listen(PORT, '127.0.0.1', () => {
  console.log(`[WhatsApp Web Gateway] Service running internally on http://127.0.0.1:${PORT}`);
  startWhatsApp();
});

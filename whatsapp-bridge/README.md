# School WhatsApp Bridge (Optional Companion Server)

This lightweight Node.js + `@whiskeysockets/baileys` server links a Director's WhatsApp account **strictly for two purposes**:
1. `POST /send-otp` — Delivering a **4-digit login OTP** to a registered school user's mobile number.
2. `POST /send-welcome` — Delivering the **English Admission Welcome** message when a new student is admitted.

*(Fee receipts are always downloaded/saved as offline PDFs inside the Android app, and Notices are delivered exclusively inside the app.)*

## Setup & Run
```bash
cd whatsapp-bridge
npm install
export BRIDGE_API_KEY="your-strong-secret-key"
export PORT=3001
npm start
```
Then open **Director Settings -> WhatsApp Bridge** in the Android app, enter your server URL (e.g. `https://your-host.example.com`) and `BRIDGE_API_KEY`, and link using either the QR code or 8-digit pairing code.

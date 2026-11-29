# yesMyes — SMS / WhatsApp forwarder (Telegram + ntfy)

Forwards incoming SMS (and optionally WhatsApp notification previews) from
an Android phone to **Telegram** and/or **ntfy.sh**, so you can read your
texts from any device. Supports multiple phones controlled from one place.

## Features

- 📩 Forwards every incoming SMS (sender + full message) with the device name
- 💬 Optional WhatsApp notification forwarding (notification access required)
- 🔄 Rejoins multi-part long SMS into a single message
- 🎛 Remote control from Telegram **or** ntfy:
  - `/start` / `/stop` — on/off for a single-device setup
  - `/start <device name>` / `/stop <device name>` — control one specific phone
  - `/start all` / `/stop all` — control every phone at once
  - **`/view`** — every online device replies with its status  
    (`📱 <name> is online — Forwarding: ON/OFF — listening for incoming messages`)
- 📱 Multi-device support — each phone has its own device name (falls back to
  the phone model if blank); all report to the same bot / ntfy topic
- 👀 Devices announce themselves when the app is opened, saved, or reboots
- 🧱 Auto-builds a debug APK via GitHub Actions — published under **Releases**
- 🔒 Bot token, chat ID, and ntfy topic are stored only on-device

## How it works

1. Android broadcasts `SMS_RECEIVED` when a text arrives
2. The app’s receiver catches it
3. Before forwarding, it polls Telegram and/or the ntfy topic for new
   `/start`, `/stop`, or `/view` commands and updates the master switch
4. If enabled, it forwards via Telegram Bot API and/or posts to ntfy.sh

Commands are only checked right before a forward attempt (or when you open
the settings screen). Nothing runs continuously in the background — light
on battery, but a `/stop` or `/view` takes effect on the next SMS (or next
settings open / reboot announce).

### `/view` (list connected devices)

Publish the text **`/view`** to your ntfy topic (or send `/view` to the
Telegram bot). Every device that has that topic/bot configured and is able
to reach the network will reply with its own status line. Collect those
replies to see which phones are online and whether forwarding is ON.

You can also target one phone: `/view MyPhone`.

## Setup

### ntfy (recommended simple path)

1. Pick a private topic name (long random string), e.g. `yesmyes-abc123xyz`
2. In the app (secret settings — tap **Help** 6 times quickly on the fake
   SIM Toolkit menu): enable **ntfy.sh**, paste the topic, set a device name,
   turn **Forwarding enabled** on, Save
3. Subscribe to the same topic on https://ntfy.sh or the ntfy app
4. Publish `/view` to the topic to list all devices that respond

### Telegram (optional)

1. Message [@BotFather](https://t.me/BotFather) → `/newbot` → copy the token
2. Send any message to your new bot
3. Get your chat ID from [@userinfobot](https://t.me/userinfobot)
4. In app settings: enable Telegram, paste token + chat ID, Save

### Build / install

- Push to `main` (or run the **Build APK** workflow) → a debug APK is
  published under the repo’s **Releases**
- Install the APK, grant SMS (and optionally notification) permissions
- Unlock settings by tapping **Help** six times within ~2.5 seconds

## Commands summary

| Command | Effect |
|---------|--------|
| `/start` or `/start all` | Enable forwarding on matching devices |
| `/stop` or `/stop all` | Disable forwarding on matching devices |
| `/start <name>` / `/stop <name>` | Only that device name |
| `/view` or `/view all` | Each matching device posts its status |
| `/view <name>` | Only that device posts its status |

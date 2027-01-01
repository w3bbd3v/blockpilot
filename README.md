<h1>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/logo-dark.svg">
    <img src=".github/logo-light.svg" alt="BlockPilot" height="64">
  </picture>
</h1>

BlockPilot is a control plane for the [BLOCKCLOCK mini](https://blockclockmini.com/) — a Bitcoin-focused E-Ink display device. It exposes the full BLOCKCLOCK API through a clean UI and adds automation on top: schedule commands to run on a cron or custom time interval, so your clock always shows exactly what you want, when you want it.

## What it does

The BLOCKCLOCK mini is a LAN-connected device with an HTTP API. BlockPilot acts as a controller that sits between you and the device, providing:

- **On-demand control** — issue any BLOCKCLOCK command from a web UI without crafting raw HTTP requests
- **Scheduled automation** — configure commands to run automatically on a cron schedule or custom interval
- **Full API coverage** — supports all BLOCKCLOCK mini API categories:
  - Display: show numbers, text, and images
  - Lighting: set LED colours, flash effects, off
  - Data selection: pick and cycle through data tags (BTC price, block height, etc.)
  - Actions: pause updates, set update rate, reboot, power down
  - Status: query current device state
- **Third-party data sources** — fetch live data from external APIs (stock prices, exchange rates, custom feeds) and push it straight to the display. Any data you can get from an HTTP endpoint can be formatted and shown on the clock.

### Example: custom stock ticker

BlockPilot fetches the current price of the `MOCK` stock from a third-party market data API, then pushes it to the BLOCKCLOCK as a two-call sequence:

```
GET http://<blockclock-ip>/api/lights/00FF00
GET http://<blockclock-ip>/api/show/text/_$157.05?pair=MOCK/USD
```

The first call turns the lights green. The second shows the price with `MOCK` over `USD` in the leftmost cell. The device draws the pair label over the first character of the text, so BlockPilot sends a throwaway `_` there. The price goes as text rather than through `/api/show/number`, which drops the decimals (`157.05` would show as `157`). The `.` shares a cell with the digit before it, so `$157.05` fits in the 6 cells left beside the label.

This illustrates a core BlockPilot concept: a **command** is a named, reusable sequence of one or more BlockClock API calls that are fired together as a single logical action. The whole flow — fetch price, format, push sequence — can be triggered on demand from the UI or run automatically on a schedule.

## Architecture

| Module              | Description                                                              |
|---------------------|--------------------------------------------------------------------------|
| `blockpilot-server` | Spring Boot backend — BLOCKCLOCK API client, scheduling engine, REST API |
| `blockpilot-client` | Vue 3 + TypeScript frontend — on-demand control and schedule management  |

## Requirements

- Java 25
- Node.js 26 LTS (auto-downloaded by Gradle if needed)
- A BLOCKCLOCK mini on the same LAN
- Gradle (wrapper included — use `./gradlew`)

## Getting started

**1. Configure your device.** Copy the example settings, then fill in your clock's address and password:

```bash
cp blockpilot-server/blockclock.example.properties blockpilot-server/blockclock.properties
```

```properties
blockclock.base-url=http://<your-device-ip>
blockclock.password=<your-password>
```

Git ignores `blockclock.properties`, so your password stays on your computer. The server reads it from the folder it runs in, which is `blockpilot-server` with the command below.

**2. Start the server:**

```bash
./gradlew :blockpilot-server:bootRun
```

**3. Start the UI** (in a separate terminal):

```bash
cd blockpilot-client && npm install && npm run dev
```

Then open **http://localhost:5173**. The UI proxies all `/api` calls to the server on port 8080.

## Development

Build all modules:

```bash
./gradlew build
```

Run server unit tests:

```bash
./gradlew :blockpilot-server:test
```

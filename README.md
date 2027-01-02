<h1>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/logo-dark.svg">
    <img src=".github/logo-light.svg" alt="BlockPilot" height="64">
  </picture>
</h1>

BlockPilot is a control plane for the [BLOCKCLOCK mini](https://blockclockmini.com/) — a Bitcoin-focused E-Ink display device. It puts the BLOCKCLOCK API behind a clean UI and adds live data from any JSON API, so your clock shows exactly what you want. Scheduling, to have it change by itself, is planned.

## What it does

The BLOCKCLOCK mini is a LAN-connected device with an HTTP API. BlockPilot acts as a controller that sits between you and the device, providing:

- **On-demand control** — issue any BLOCKCLOCK command from a web UI without crafting raw HTTP requests
- **Live view** — see what the clock is showing right now, drawn like the real thing and kept up to date
- **Broad API coverage** — controls for each BLOCKCLOCK mini API category:
  - Display: show text, prices, and images
  - Lighting: set LED colours, flash effects, off
  - Data selection: pick and cycle through data tags (BTC price, block height, etc.)
  - Actions: pause updates, set update rate, reboot, power down
  - Status: query current device state
- **Third-party data sources** — fetch live data from external APIs (stock prices, exchange rates, custom feeds) and push it straight to the display. Any single value in a JSON response can be formatted and shown on the clock.

### Planned

- **Saved commands** — name a sequence of actions, such as lights then text, and run it with one click
- **Scheduled automation** — run commands automatically on a cron schedule or custom interval
- **Saved data sources** — data sources are kept in memory for now, so they are lost when the server restarts

### Example: custom stock ticker

BlockPilot fetches the current price of the `MOCK` stock from a third-party market data API, then shows it on the BLOCKCLOCK:

```
GET http://<blockclock-ip>/api/show/text/_$157.05?pair=MOCK/USD
```

This shows the price with `MOCK` over `USD` in the leftmost cell. The device draws the pair label over the first character of the text, so BlockPilot sends a throwaway `_` there. The price goes as text rather than through `/api/show/number`, which drops the decimals (`157.05` would show as `157`). The `.` shares a cell with the digit before it, so `$157.05` fits in the 6 cells left beside the label.

The whole flow — fetch the price, format it, send it — runs when you click **Display** in the UI.

## Architecture

| Module              | Description                                                            |
|---------------------|------------------------------------------------------------------------|
| `blockpilot-server` | Spring Boot backend — BLOCKCLOCK API client, data sources, REST API    |
| `blockpilot-client` | Vue 3 + TypeScript frontend — live view, on-demand control, and admin  |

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

How long BlockPilot waits before giving up is set in `blockpilot-server/src/main/resources/application.properties`. Use a value such as `500ms`, `20s` or `1m`, then restart the server:

| Setting                       | Default | Waits for                                         |
|-------------------------------|---------|---------------------------------------------------|
| `data-sources.timeout`        | `10s`   | A third-party API to connect, and to reply        |
| `blockclock.firmware.timeout` | `10s`   | Coinkite's firmware list to connect, and to reply |
| `blockclock.connect-timeout`  | `5s`    | The clock to connect                              |
| `blockclock.response-timeout` | `30s`   | The clock to reply                                |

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

Run the server and client unit tests:

```bash
./gradlew :blockpilot-server:test
./gradlew :blockpilot-client:test
```

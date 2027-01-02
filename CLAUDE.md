# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Run the server
./gradlew :blockpilot-server:bootRun

# Build all modules
./gradlew build

# Run server tests
./gradlew :blockpilot-server:test

# Run client tests
./gradlew :blockpilot-client:test

# Run the client dev server (needs the server running)
cd blockpilot-client && npm run dev

# Run a single server test class
./gradlew :blockpilot-server:test --tests "com.blockpilot.server.BlockpilotServerApplicationTests"
```

## Architecture

BlockPilot is a control plane for the BLOCKCLOCK mini (a Bitcoin-focused E-Ink display). It puts the BLOCKCLOCK HTTP API behind a UI and shows live values from third-party data sources. Scheduling and saved commands are planned, not built.

Multi-module Gradle project (Java 25, Spring Boot 4):

- **`blockpilot-server`** — Spring Boot backend: the BLOCKCLOCK API client, data sources, and the REST API. Data sources are kept in memory, so they are lost on a restart.
- **`blockpilot-client`** — Vue 3 + TypeScript UI built with Vite. The dev server proxies `/api` to the server on port 8080.

Common Gradle config (Java toolchain, JUnit platform, repositories) lives in the root `build.gradle` and applies to all subprojects. Module-specific dependencies go in each module's own `build.gradle`.

The device's address and password live in `blockpilot-server/blockclock.properties`, which Git ignores (see `blockclock.example.properties`). Never commit them or put them in `application.properties`.

### Core domain concept

A **command** is a named, reusable sequence of one or more BLOCKCLOCK API calls fired together as a single logical action. Naming, saving and scheduling commands isn't built yet; today each UI action runs its calls straight away. Third-party HTTP data sources can be fetched and formatted before being pushed to the device.

In code, each BLOCKCLOCK API call is a `BlockClockCommand` record in `com.blockpilot.server.blockclock` (e.g. `ShowText`, `SetColor`, `Reboot`): it knows its path, which `RateLimit` it counts against, and how to read the reply. `BlockClockClient` has one method, `execute(command)`. Several calls that belong together go in a `CommandSequence`; run any `BlockClockAction` with `action.runOn(client)`. To support a new device endpoint, add a command record — not a client method. Callers get `RateLimitedBlockClockClient` (a proxy in front of `HttpBlockClockClient`): after the device reports a wait, it refuses commands under the same `RateLimit` until the wait is over.

### Client

- `App.vue` lays out the tabs, with Now Showing above all of them. Each card is a panel in `src/components`; every tab stays mounted and is only hidden.
- `src/api` holds the REST calls. Panels run them through `useStatusAction`, or `useDisplayAction` when they change the display, so Now Showing is read again afterwards.
- The clock's limits (cells, label lengths, images) come from `GET /api/capabilities`. Use `useCapabilities()` instead of copying a limit into the client.
- Rules about how the clock draws things are plain functions (`nowShowing.ts`, `tinyText.ts`, `displayCells.ts`), tested without mounting the app.
- Colors are CSS variables in `style.css`, with a value for both the dark and the light theme.

## Style

Follow Clean Code practices. Only comment complex code — no obvious or redundant comments.

### Package structure

`com.blockpilot.server` — root package for the server module. Inside it, one package per feature:

- `blockclock` — talking to the device: commands, value objects that validate on creation, and the client
- `display`, `admin` — REST endpoints that run BLOCKCLOCK commands
- `datasource` — third-party data sources: fetching, formatting and showing a value
- `firmware` — the check for newer firmware
- `capabilities` — the device's limits, served to the client

### BlockClock references

Use BlockClock's API documentation, found at: https://blockclockmini.com/api.
Use BlockCLock's product page for more information, found at: https://blockclockmini.com.

### BlockClock device behaviour

Verified against a BLOCKCLOCK mini on firmware 1.2.3; not all of this is in the API docs.

- **Auth:** HTTP Digest with an empty username and the device password (`curl --digest -u :PASSWORD`).
- **Rate limit:** display updates (`/api/show/*`, `/api/pick/*`) are limited to one per minute; `/api/lights`, `/api/image/*` and `/api/ou_text/*` are not. Over the limit the device returns 429 with the wait only in the body (`{"error": "Please wait 53.4 seconds"}`) — there is no `Retry-After` header.
- **Paths are shown literally:** the device decodes nothing, so `%20` or `+` appear as characters. Text must be sent unencoded, with raw spaces in the request path (see `HttpBlockClockClient` and `UrlSafeText`).
- **Picking tags:** a failed `/api/pick/<tag>` (404) still counts against the rate limit and leaves `-------` on the display until another tag is picked. Only pick tags listed by `/api/status`.
- **No uploaded values:** `/api/set` and `/api/set/raw` return 404.
- **Undocumented images:** besides the eight in the docs, `comma` and `dot` work with `/api/image/{0..6}/{name}` (found with `scripts/find-blockclock-images.sh`).
- **Over/under text:** `/api/ou_text/{0..6}/{over}/{under}` draws small text in one cell (4 characters each, sometimes 5). An empty under part works (`/api/ou_text/6/.90/` → `{"status": "Show over/under '.90/' in position 6"}`), and it returned 200 straight after a `show/text`, so it doesn't seem to count against the display limit. Sent after `show/text/_$1557?pair=MOCK/USD`, it gives the clock's own price layout: small cents high in the last cell.
- **Tiny text (`tl`, `br`):** `/api/show/text` and `/api/show/number` take `tl=` (top left) and `br=` (bottom right) query values, drawn in tiny type and reported by `/api/status` as `rendered.tl_text` / `br_text`. Unlike the path, query values *are* decoded: `%20` and `+` both arrive as spaces. A long `tl` wraps between words from cell to cell, about 16 characters a cell (`tl=MOCK+Share+Price+on+a+much+longer+line` → "MOCK Share Price" / "on a much longer" / "line"). Whatever wraps past the seventh cell isn't drawn (a 98-character description that wrapped to eight lines lost its last word), so BlockPilot only accepts descriptions that fit. It takes no cells and works with a pair label. `br=Close` sits centred at the bottom of the last cell, whether that cell is blank or holds a big character (`show/text/1234567?br=Close` shows it under the 7). Drawing into a cell after the text wipes out the tiny text in that cell, yet `/api/status` still reports the whole `tl_text` / `br_text`: small cents from `ou_text/6/...` wipe the note (so a note can't be combined with small cents), and an image from `/api/image/{n}/...` wipes the description's line over that cell while the other cells keep theirs. A pair label sent with the text (`pair=`) doesn't wipe anything.
- **Status:** `/api/status` isn't rate limited. `rendered.contents` lists the seven cells left to right: a character (`"4"`, `"7."`, `" "`), a pair or over/under text as `"/TOP/BOTTOM"` (small cents: `"/.43/"`), or an image as `"=name"` (`"=honey"`). `showing` is the clock's own data tag, or `static.api` for anything sent through the API (then `label` is null). A leading space in sent text draws as a blank cell, so right-aligned prices work. `tags` lists the clock's own data tags in its programmed sequence (e.g. `["cm.markets.price", "coinbase.ETH-USD.spot"]`); there is nothing about the lights.
- **Firmware releases:** Coinkite lists every published file in `https://blockclockmini.com/firmware/signatures.txt`, named `YYYY-MM-DDTHHMM-vX.Y.Z-bc-mini.bin` (newest at the time of writing: `2024-12-11T1705-v1.2.3-bc-mini.bin`). `FirmwareChecker` reads that list; `latest.bin` is the update file itself. Installing is done from the BlockClock's own System Settings page.
- **Power down is one-way:** `/api/action/powerdown` replies `{"action": "powerdown", "status": "Done/will do"}`, then the API is gone. There is no power-up API; the clock must be switched on by hand.
- **7 cells:** a `.` is drawn in the same cell as the character before it (`1234.567` fits). `DisplayText` (server) and `displayCells.ts` (client) enforce this; a pair label leaves 6. Not yet checked on the device: whether `,` or `:` share a cell, and what it does with longer text.
- **Numbers:** `/api/show/number` truncates to a whole number (`248.80` shows `248`), so values with decimals are sent as text, which is left-aligned.
- **`pair` covers the first character of text:** the text is laid out first and the pair label is drawn over cell 1, so send a throwaway first character (`_157.05?pair=MOCK/USD`). `sym` on text is appended after the value (`248.80 $`).

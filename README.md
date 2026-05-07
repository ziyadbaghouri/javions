# Javions

A real-time ADS-B aircraft tracking application built in Java with JavaFX, developed as part of the **CS108** course at **EPFL** (2023).

The app receives ADS-B (Automatic Dependent Surveillance–Broadcast) radio signals broadcast by aircraft on 1090 MHz, decodes them, and displays live aircraft positions on an interactive OpenStreetMap-based map.

---

## What is ADS-B?

ADS-B is a surveillance technology where aircraft continuously broadcast their identity, position, altitude, speed, and heading using a Mode S Extended Squitter (DF17) radio message. These signals can be received with a cheap SDR (Software Defined Radio) USB dongle and decoded entirely in software — no network or subscription required.

Each raw ADS-B message is 112 bits long and protected by a CRC-24 checksum. Position is encoded using the **CPR (Compact Position Reporting)** algorithm, which requires pairs of even/odd messages to decode an exact geographic coordinate.

---

## Features

- **Live ADS-B decoding** from a raw radio sample stream (SDR input) or a pre-recorded binary file
- **Interactive map** powered by OpenStreetMap tiles with smooth pan (drag) and zoom (scroll wheel)
- **Aircraft icons** rendered as SVGs, rotating to match the aircraft's heading
- **Altitude colour coding** using the PLASMA colour ramp — icons and trajectories shift from deep purple (low) to yellow (high altitude)
- **Flight trajectories** drawn on the map with a per-segment linear colour gradient based on altitude change
- **Aircraft info labels** showing registration/callsign, speed (km/h), and altitude (m), visible at zoom level ≥ 11 or when selected
- **Sortable data table** with columns: ICAO address, callsign, registration, model, type designator, description, longitude, latitude, altitude, speed
- **Double-click to follow** — double-clicking a row in the table centres the map on that aircraft
- **Status bar** displaying the current number of tracked aircraft and total messages received
- **Automatic purge** — aircraft not heard from in the last 60 seconds are removed from the view
- **Tile caching** — OSM tiles are cached both on disk (`tile-cache/`) and in memory (LRU, up to 100 tiles) to avoid redundant network requests

---

## Architecture

The app is split into four main packages:

### `ch.epfl.javions` — Core utilities
| Class | Role |
|---|---|
| `Bits` | Bit extraction from `long` values |
| `ByteString` | Immutable byte sequence with range-read support |
| `Crc24` | CRC-24 checksum computation |
| `GeoPos` | Geographic coordinates stored as T32 fixed-point integers |
| `WebMercator` | Converts geographic coordinates to Web Mercator pixel coordinates |
| `Units` | Unit conversion (angles, speeds, distances) |
| `Math2` | Clamping and interpolation helpers |

### `ch.epfl.javions.demodulation` — Signal processing
Converts a raw stream of radio samples into `RawMessage` objects.

| Class | Role |
|---|---|
| `SamplesDecoder` | Decodes signed 16-bit PCM samples from the input stream |
| `PowerComputer` | Computes instantaneous signal power (I² + Q²) from sample pairs |
| `PowerWindow` | Sliding window over the power signal for preamble detection |
| `AdsbDemodulator` | Detects the ADS-B preamble (σP ≥ 2·σV), extracts and validates 112-bit messages |

### `ch.epfl.javions.adsb` — Message decoding
Parses raw validated bytes into typed, structured messages.

| Class | Role |
|---|---|
| `RawMessage` | A validated 14-byte ADS-B frame with timestamp (nanoseconds) |
| `MessageParser` | Dispatches a `RawMessage` to the correct decoder based on type code |
| `AircraftIdentificationMessage` | TC 1–4: callsign and aircraft category |
| `AirbornePositionMessage` | TC 9–18: CPR-encoded latitude/longitude and barometric altitude |
| `AirborneVelocityMessage` | TC 19: ground speed or airspeed, and track/heading angle |
| `CprDecoder` | Decodes a geographic position from a pair of even/odd CPR messages |
| `AircraftStateAccumulator` | Accumulates messages for a single aircraft and updates its state |

### `ch.epfl.javions.aircraft` — Aircraft database
Looks up static aircraft data from the bundled `aircraft.zip` database (sourced from the OpenSky Network).

| Class | Role |
|---|---|
| `IcaoAddress` | 6-character hex ICAO 24-bit address |
| `AircraftDatabase` | Binary-searches the ZIP for an aircraft by ICAO address |
| `AircraftData` | Registration, model name, type designator, description, wake turbulence category |

### `ch.epfl.javions.gui` — JavaFX interface
| Class | Role |
|---|---|
| `Main` | Entry point; wires all components, starts the message thread and `AnimationTimer` |
| `TileManager` | Downloads and caches 256×256 OSM tiles (disk + LRU memory cache) |
| `MapParameters` | Observable zoom level and top-left pixel offset of the visible map area |
| `BaseMapController` | Renders the tiled map on a `Canvas`; handles drag and scroll zoom |
| `ObservableAircraftState` | Observable JavaFX model for a single aircraft (position, altitude, speed, trajectory) |
| `AircraftStateManager` | Maintains the set of currently visible aircraft; purges stale ones every second |
| `AircraftController` | Overlays aircraft icons, labels, and trajectories on top of the map |
| `AircraftIcon` | Maps aircraft type/description to an SVG path; determines if the icon can rotate |
| `ColorRamp` | Interpolates a colour along the PLASMA palette given a normalised altitude value |
| `AircraftTableController` | Sortable `TableView` of all tracked aircraft with numeric comparators |
| `StatusLineController` | Status bar binding aircraft count and message count |

---

## Threading model

```
[Radio / file] ──► [Message thread] ──► ConcurrentLinkedQueue ──► [AnimationTimer / JavaFX thread]
```

- A **daemon thread** reads from the input (SDR stdin or binary file), demodulates or deserialises messages, and enqueues them into a `ConcurrentLinkedQueue<Message>`.
- A **JavaFX `AnimationTimer`** drains the queue on every frame, calls `AircraftStateManager.updateWithMessage()`, and triggers a purge every second.
- This design keeps the UI responsive regardless of the message rate.

---

## Requirements

- **Java 17+**
- **JavaFX (OpenJFX) 20**
- **JUnit Jupiter** (tests only)
- An internet connection for the first run (to download map tiles — they are cached afterward)

---

## Running the app

Open the project in **IntelliJ IDEA** and run `Main.java`. The app supports two input modes:

**1. Pre-recorded binary file** (easiest way to try it):
```
Run > Edit Configurations > Program arguments: path/to/messages_20230318_0915.bin
```
The file is replayed in real time, honouring the original timestamps.

**2. Live SDR input** (no arguments):
Pipe the raw sample stream from an SDR receiver into standard input:
```bash
rtl_sdr -f 1090000000 -s 2000000 - | java -jar javions.jar
```
The app demodulates the 1090 MHz signal on the fly.

---

## Project structure

```
javions/
├── src/ch/epfl/javions/
│   ├── adsb/              # ADS-B message decoding
│   ├── aircraft/          # Aircraft database lookup
│   ├── demodulation/      # Signal demodulation
│   ├── gui/               # JavaFX UI
│   ├── Bits.java
│   ├── ByteString.java
│   ├── Crc24.java
│   ├── GeoPos.java
│   ├── Math2.java
│   ├── Preconditions.java
│   ├── Units.java
│   └── WebMercator.java
├── test/                  # JUnit 5 test suite
├── resources/
│   ├── aircraft.zip       # Aircraft database (OpenSky Network)
│   ├── aircraft.css       # Styles for map aircraft icons and labels
│   ├── table.css          # Styles for the data table
│   └── status.css         # Styles for the status bar
└── Javions.iml            # IntelliJ module file
```

---

## Authors

**Ziyad BAGHOURI** and **Nada EZZITI** — EPFL, CS108, 2023

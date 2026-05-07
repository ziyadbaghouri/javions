# Javions

An ADS-B aircraft tracking application built in Java with JavaFX, developed as part of the CS108 course at EPFL.

The app receives ADS-B radio signals broadcast by aircraft, decodes them, and displays live aircraft positions on an interactive OpenStreetMap-based map.

## Features

- Real-time aircraft tracking on an interactive map
- ADS-B signal demodulation from raw radio samples or pre-recorded binary files
- Aircraft info table (ICAO address, registration, callsign, altitude, speed, position)
- Flight trajectory drawn on the map with altitude-based colour gradient (PLASMA colour ramp)
- Aircraft icons that rotate to match heading
- OpenStreetMap tile rendering with pan and zoom

## Project structure

```
src/ch/epfl/javions/
├── adsb/          # ADS-B message decoding (raw messages, position, velocity, identification)
├── aircraft/      # Aircraft database lookup (ICAO address, registration, type)
├── demodulation/  # Signal demodulation from raw radio samples
├── gui/           # JavaFX UI (map, aircraft controller, table, status line)
├── Bits.java      # Bit manipulation utilities
├── ByteString.java
├── Crc24.java     # CRC-24 checksum
├── GeoPos.java    # Geographic coordinates
├── Math2.java
├── Units.java     # Unit conversions
└── WebMercator.java
```

## Requirements

- Java 17+
- JavaFX (OpenJFX) 20
- JUnit Jupiter (for tests)

## Running

Open in IntelliJ IDEA and run `Main.java`. The app can read ADS-B data from:
- **Standard input** (live radio receiver piped in): run with no arguments
- **A pre-recorded file**: pass the file path as a command-line argument

The aircraft database (`resources/aircraft.zip`) is bundled and loaded automatically.

## Authors

Ziyad BAGHOURI and Nada EZZITI — EPFL, 2023

# PMWeather Supercell Shapes

PMWeather Supercell Shapes is a NeoForge addon for ProtoManly's Weather. It adds extra supercell morphology presets and exposes commands for spawning or reshaping PMWeather supercells.

## What It Adds

- Automatic morphology assignment for newly initialized natural supercells.
- Presets for classic, low-precipitation, high-precipitation, mothership, sculpted, rain-wrapped, mini supercell, and wedge-machine structures.
- Operator commands for testing or cinematic setups.
- PMWeather addon registration for the 0.16.4 and 0.16.5 compatibility line.

## Commands

Requires permission level 2.

```mcfunction
/supercellshapes list
/supercellshapes spawn <preset> [distance] [aimAtPlayer] [visualOnly]
/supercellshapes reshape <preset> [radius]
```

Alias:

```mcfunction
/scshape
```

Examples:

```mcfunction
/scshape spawn mothership 1200 true false
/scshape reshape wedge_machine 2500
```

## Presets

- `classic`
- `high_precip`
- `low_precip`
- `mini_supercell`
- `mothership`
- `rain_wrapped`
- `sculpted`
- `wedge_machine`

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- ProtoManly's Weather 0.16.4-alpha
- PMWeatherAPI 0.16.4.1

## Build

```powershell
.\gradlew.bat build
```

The built jar will be in `build/libs`.

# TwilightFox Plugins — PaperMC 1.21+ RPG Ecosystem

![Stack](https://shields.ioJava-21-ED8B00?logo=openjdk&logoColor=white) ![Type](https://shields.ioPaperMC-1.21+-2EA043) ![Build](https://shields.iobuild-passing-brightgreen)

Modular 10-plugin RPG and 3D action ecosystem for PaperMC 1.21+ (Java 21) featuring custom items, races, bosses, and automated JAR builds.

## Key Features

- **Shared Core Engine** — centralized RPG stats, custom item registry, and cross-plugin event bus.
- **Rich Gameplay Modules** — playable races, skill trees, custom brewing, artifacts, and world events.
- **Automated Multi-Build** — single-command Python orchestrator compiling all 10 Gradle/Maven plugins.

## System Architecture

| Module | Responsibility |
| :--- | :--- |
| `TwilightCoreEngine/` | Shared RPG framework, custom items, and event bus |
| `TwilightBreweryAddon/` | Custom brewing recipes and status effect engine |
| `TwilightRaces & Artifacts/` | Playable races, skill trees, and relic gear |
| `build_all.py` | Automated multi-plugin JAR build pipeline |

## Quick Start

```bash
git clone https://github.comTwilightFox-Plugins.git
cd TwilightFox-Plugins
python build_all.py
```

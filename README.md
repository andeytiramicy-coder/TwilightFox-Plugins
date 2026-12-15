# TwilightFox-Plugins — Modular 10-Plugin RPG & 3D Action Ecosystem

![Java 21](https://img.shields.io/badge/TwilightFox-Plugins-active-2EA043)
![PaperMC 1.21+](https://img.shields.io/badge/TwilightFox-Plugins-active-2EA043)
![Suite Architecture](https://img.shields.io/badge/TwilightFox-Plugins-active-2EA043)
![Build Automation](https://img.shields.io/badge/TwilightFox-Plugins-active-2EA043)

> **Cohesive, event-driven 10-plugin RPG and 3D action suite engineered for PaperMC 1.21+ on Java 21.** Unifies custom combat physics, playable races, relics, professions, custom crafting, server economies, dynamic world events, and automated resource realms around a central core API and single-command Python build orchestrator.

---

## Key Features

- **Unified Core API & Shared Persistence (`TwilightCoreEngine`):** Centralizes player profiles, custom attribute modifiers, cooldown registries, SQLite/YAML data storage, and cross-plugin event hooks so every module interoperates without tight coupling.
- **Playable Races & Class Passives (`TwilightRaces`):** Provides selectable fantasy lineages with unique active abilities, elemental resistances, movement buffs, and visual particle/model traits.
- **3D Action Combat & Relics (`TwilightArtifacts`):** Implements custom weapons, off-hand artifacts, active skill triggers, custom model data (`CustomModelData`), and projectile/hitbox mechanics built on PaperMC 1.21+ APIs.
- **Deep Progression & Custom Crafting (`TwilightProfessions`, `TwilightCrafts`, `TwilightBreweryAddon`):** Links gathering/crafting skill trees with custom workstation recipes, tiered alchemical brews, and quality-scaled item modifiers.
- **Player Economy, Hub & Dynamic Worlds (`TwilightShop`, `TwilightHub`, `TwilightEvents`, `TwilightResourceWorld`):** Delivers GUI storefronts, lobby selectors, scheduled server-wide boss/invasion events, and auto-resetting resource dimensions.
- **One-Command Multi-Module Build Pipeline (`build_all.py`):** Automates compilation, dependency resolution, shaded JAR packaging, and artifact collection across all 10 plugins in deterministic dependency order.

---

## Plugin Modules Architecture

| # | Plugin Module | Role & Tier | Core Responsibilities & Integrations |
| :--- | :--- | :--- | :--- |
| **01** | `TwilightCoreEngine` | **Core Foundation** | Shared RPG stats, persistent player data manager, PDC (PersistentDataContainer) helpers, custom UI/scoreboard service, and internal event bus. |
| **02** | `TwilightRaces` | **Character Identity** | Race selection GUI, passive attribute scaling, racial active skills, mana/stamina integration, and lore progression milestones. |
| **03** | `TwilightArtifacts` | **Combat & Gear** | Legendary weapons, active/passive relic abilities, 3D custom-modeled gear, elemental damage calculations, and durability/upgrade tiers. |
| **04** | `TwilightProfessions` | **Progression System** | Gathering and crafting XP curves (Mining, Herbalism, Smithing, Alchemy), mastery perks, and level-gated recipe unlocks. |
| **05** | `TwilightCrafts` | **Item Synthesis** | Custom shaped/shapeless/station crafting recipes, multi-ingredient blueprints, quality rolls, and integration with `TwilightProfessions`. |
| **06** | `TwilightBreweryAddon` | **Alchemy & Consumables** | Custom cauldron fermentation, distillation stages, aging barrels, and multi-effect combat/utility potions hooked into core stats. |
| **07** | `TwilightShop` | **Server Economy** | Categorized GUI markets, dynamic supply/demand pricing, NPC merchant bindings, and Vault/internal currency transactions. |
| **08** | `TwilightHub` | **Lobby & Navigation** | Spawn protection, server/realm selector compass menus, cosmetics, parkour checkpoints, and player onboarding flow. |
| **09** | `TwilightEvents` | **World Encounters** | Scheduled world bosses, meteor/rift invasions, dynamic loot tables, contribution leaderboards, and global announcements. |
| **10** | `TwilightResourceWorld` | **Dimension Lifecycle** | Isolated mining/gathering worlds with scheduled terrain regeneration, biome presets, border enforcement, and safe teleportation. |

---

## Build Pipeline (`build_all.py`)

The suite includes a Python build orchestrator (`build_all.py`) that compiles all 10 Java 21 modules in topological dependency order (`TwilightCoreEngine` first, followed by feature and integration plugins) and collects ready-to-deploy `.jar` artifacts.

### Pipeline Stages

1. **Environment & JDK Verification:** Validates that **Java 21** (`javac` / `java -version`) and the configured build tool (Maven / Gradle wrapper) are available on `PATH`.
2. **Core-First Compilation:** Builds `TwilightCoreEngine` and installs/exposes its API artifacts so downstream modules compile against the latest internal signatures.
3. **Parallel / Sequential Module Packaging:** Compiles the remaining 9 plugins, bundles resources (`plugin.yml`, `config.yml`, language files), and verifies manifest versions.
4. **Artifact Collection:** Copies all 10 compiled `.jar` files into a unified output directory (`dist/` or `target/`) for direct drop-in deployment.

### Running the Build

```bash
# Build all 10 plugins in dependency order
python build_all.py

# Optional: Clean previous build artifacts before compiling
python build_all.py --clean
```

---

## Quick Start

### 1. Server Requirements

- **Server Software:** PaperMC **1.21+** (or Purpur 1.21+ fork).
- **Runtime:** **Java 21** (Eclipse Temurin / Oracle JDK 21).
- **Build Host:** Python **3.10+** (for executing `build_all.py`).

### 2. Compilation & Deployment

```bash
# 1. Clone the repository
git clone https://github.com/andeytiramicy-coder/TwilightFox-Plugins.git

cd TwilightFox-Plugins

# 2. Compile all 10 plugins via the Python orchestrator
python build_all.py

# 3. Copy all generated JARs into your PaperMC server plugins folder
copy dist\*.jar C:\Servers\Paper121\plugins\
```

### 3. First Boot & Load Order

1. Start the PaperMC 1.21+ server (`java -Xms4G -Xmx4G -jar paper-1.21.jar nogui`).
2. Verify in console logs that `TwilightCoreEngine` initializes first, followed by the 9 dependent modules without missing-dependency warnings.
3. Configure module-specific settings inside `plugins/Twilight*/config.yml` and reload via `/twilight reload`.

---

## Repository Structure

```text
TwilightFox-Plugins/
├── dist/
│   ├── TwilightArtifacts-1.0.0.jar
│   ├── TwilightBreweryAddon-1.0.0.jar
│   ├── TwilightCrafts-1.0.0.jar
│   ├── TwilightFurniture-1.0.0.jar
│   ├── TwilightHub-1.0.0.jar
│   ├── TwilightProfessions-1.0.0.jar
│   ├── TwilightRaces-1.0.0.jar
│   ├── TwilightResourceWorld-1.0.0.jar
│   └── TwilightShop-1.0.0.jar
├── TwilightArtifacts/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightBreweryAddon/
│   ├── bin/
│   │   └── main/
│   ├── ready_plugins/
│   │   ├── BreweryX-3.7.1.jar
│   │   └── TwilightBreweryAddon-1.0.0.jar
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── jar_build.log
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── README.ru.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightCrafts/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightEvents/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightFurniture/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightHub/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightProfessions/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightRaces/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── TwilightResourceWorld/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   ├── tasks.txt
│   └── watcher_config.json
├── TwilightShop/
│   ├── bin/
│   │   └── main/
│   ├── src/
│   │   └── main/
│   ├── .gitignore
│   ├── build.gradle.kts
│   ├── PROJECT_CONTEXT.txt
│   ├── README.md
│   ├── settings.gradle.kts
│   └── tasks.txt
├── .gitignore
├── build_all.py
├── PROJECT_CONTEXT.txt
├── README.md
├── README.ru.md
└── tasks.txt
```

---

## Development Conventions

- **Java 21 & Modern Paper API:** Use Java 21 records, pattern matching, `PersistentDataContainer`, and Paper Adventure `Component` text formatting instead of legacy string color codes.
- **Core-First Dependency Rule:** Feature plugins (`TwilightRaces`, `TwilightArtifacts`, `TwilightEvents`, etc.) depend on `TwilightCoreEngine`, while `TwilightCoreEngine` must never import classes from downstream modules.

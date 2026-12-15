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

## 📂 Архитектура проекта

```text
TwilightFox-Plugins/
├── dist/
├── TwilightArtifacts/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── artifacts/
│   │       │           ├── ArtifactFactory.class
│   │       │           ├── ArtifactListener.class
│   │       │           └── TwilightArtifactsPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── artifacts/
│   │       │               ├── ArtifactFactory.java
│   │       │               ├── ArtifactListener.java
│   │       │               └── TwilightArtifactsPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── TwilightBreweryAddon/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── brewery/
│   │       │           ├── minigame/
│   │       │           │   ├── BrewMinigameListener.class
│   │       │           │   ├── BrewMinigameManager$MinigameHolder.class
│   │       │           │   ├── BrewMinigameManager$Session.class
│   │       │           │   └── BrewMinigameManager.class
│   │       │           ├── recipes/
│   │       │           │   ├── CustomDrinkRegistry$DrinkConfig.class
│   │       │           │   └── CustomDrinkRegistry.class
│   │       │           ├── BrewBookFactory.class
│   │       │           ├── CauldronAnimations$1.class
│   │       │           ├── CauldronAnimations$2.class
│   │       │           ├── CauldronAnimations$3.class
│   │       │           ├── CauldronAnimations.class
│   │       │           ├── CauldronHoloFormatter.class
│   │       │           ├── CauldronState.class
│   │       │           ├── CauldronStirManager$1.class
│   │       │           ├── CauldronStirManager$2.class
│   │       │           ├── CauldronStirManager.class
│   │       │           ├── CauldronWorldWidget$1.class
│   │       │           ├── CauldronWorldWidget$ButtonType.class
│   │       │           ├── CauldronWorldWidget$HitAction.class
│   │       │           ├── CauldronWorldWidget$WidgetSession.class
│   │       │           ├── CauldronWorldWidget.class
│   │       │           ├── DrinkConsumeListener.class
│   │       │           ├── DrinkItemFactory.class
│   │       │           ├── DrinkSpecialEffects.class
│   │       │           ├── RecipeHintMatcher$HintResult.class
│   │       │           ├── RecipeHintMatcher.class
│   │       │           └── TwilightBreweryPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── ready_plugins/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── brewery/
│   │       │               ├── minigame/
│   │       │               │   ├── BrewMinigameListener.java
│   │       │               │   └── BrewMinigameManager.java
│   │       │               ├── recipes/
│   │       │               │   └── CustomDrinkRegistry.java
│   │       │               ├── BrewBookFactory.java
│   │       │               ├── CauldronAnimations.java
│   │       │               ├── CauldronHoloFormatter.java
│   │       │               ├── CauldronState.java
│   │       │               ├── CauldronStirManager.java
│   │       │               ├── CauldronWorldWidget.java
│   │       │               ├── DrinkConsumeListener.java
│   │       │               ├── DrinkItemFactory.java
│   │       │               ├── DrinkSpecialEffects.java
│   │       │               ├── RecipeHintMatcher.java
│   │       │               └── TwilightBreweryPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── jar_build.log
│   ├── README.md
│   ├── README.ru.md
│   └── settings.gradle.kts
├── TwilightCrafts/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── crafts/
│   │       │           ├── CraftItemListener.class
│   │       │           ├── CustomRecipeManager.class
│   │       │           └── TwilightCraftsPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── crafts/
│   │       │               ├── CraftItemListener.java
│   │       │               ├── CustomRecipeManager.java
│   │       │               └── TwilightCraftsPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── TwilightEvents/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── events/
│   │       │           ├── EventCommand.class
│   │       │           ├── EventListener.class
│   │       │           └── TwilightEventsPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── events/
│   │       │               ├── EventCommand.java
│   │       │               ├── EventListener.java
│   │       │               └── TwilightEventsPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── TwilightFurniture/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── furniture/
│   │       │           ├── FurnitureListener.class
│   │       │           ├── FurnitureManager.class
│   │       │           └── TwilightFurniturePlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── furniture/
│   │       │               ├── FurnitureListener.java
│   │       │               ├── FurnitureManager.java
│   │       │               └── TwilightFurniturePlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── TwilightHub/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── hub/
│   │       │           ├── HubListener.class
│   │       │           └── TwilightHubPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── hub/
│   │       │               ├── HubGuiManager.java
│   │       │               ├── HubListener.java
│   │       │               ├── LuckPermsSetupManager.java
│   │       │               └── TwilightHubPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           ├── luckperms_groups.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── TwilightProfessions/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── professions/
│   │       │           ├── AlchemySystem.class
│   │       │           ├── EnchantSystem.class
│   │       │           ├── ProfessionListener.class
│   │       │           ├── SmithingSystem.class
│   │       │           ├── TwilightProfessionsPlugin$WindowCounter.class
│   │       │           └── TwilightProfessionsPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── professions/
│   │       │               ├── AlchemySystem.java
│   │       │               ├── EnchantSystem.java
│   │       │               ├── ProfessionListener.java
│   │       │               ├── SmithingSystem.java
│   │       │               └── TwilightProfessionsPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── TwilightRaces/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── races/
│   │       │           ├── RaceAbilityListener.class
│   │       │           ├── RaceGuiListener.class
│   │       │           ├── RaceManager.class
│   │       │           └── TwilightRacesPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── races/
│   │       │               ├── RaceAbilityListener.java
│   │       │               ├── RaceGuiListener.java
│   │       │               ├── RaceManager.java
│   │       │               └── TwilightRacesPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── TwilightResourceWorld/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── resworld/
│   │       │           ├── ResourceWorldCommand.class
│   │       │           ├── ResourceWorldManager.class
│   │       │           └── TwilightResourceWorldPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── resworld/
│   │       │               ├── ResourceWorldCommand.java
│   │       │               ├── ResourceWorldManager.java
│   │       │               └── TwilightResourceWorldPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   ├── settings.gradle.kts
│   └── watcher_config.json
├── TwilightShop/
│   ├── bin/
│   │   └── main/
│   │       ├── ru/
│   │       │   └── twilightfox/
│   │       │       └── shop/
│   │       │           ├── EconomyManager.class
│   │       │           ├── ShopGuiManager.class
│   │       │           ├── ShopListener.class
│   │       │           └── TwilightShopPlugin.class
│   │       ├── config.yml
│   │       └── plugin.yml
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── ru/
│   │       │       └── twilightfox/
│   │       │           └── shop/
│   │       │               ├── EconomyManager.java
│   │       │               ├── ShopGuiManager.java
│   │       │               ├── ShopListener.java
│   │       │               └── TwilightShopPlugin.java
│   │       └── resources/
│   │           ├── config.yml
│   │           └── plugin.yml
│   ├── build.gradle.kts
│   ├── README.md
│   └── settings.gradle.kts
├── build_all.py
├── README.md
└── README.ru.md
```

# TwilightFox-Plugins

Единый монорепозиторий всех плагинов экосистемы **TwilightFox** для серверов **PaperMC** (Minecraft 1.21+).

## Состав пакета (10 модулей)

| Плагин | Версия | API | Описание |
| :--- | :---: | :---: | :--- |
| `TwilightArtifacts` | `1.0.0` | `1.21` | Система уникальных артефактов сервера TwilightFox |
| `TwilightBreweryAddon` | `1.0.0` | `1.21` | Аддон BreweryX с интерактивной мини-игрой варки и кастомными напитками |
| `TwilightCrafts` | `1.0.0` | `1.21` | Кастомные крафты невидимых рамок, блоков света и кристалла смены расы |
| `TwilightEvents` | `1.0.0` | `1.21` | 6 автоматических и ручных ивентов сервера TwilightFox |
| `TwilightFurniture` | `1.0.0` | `1.21` | Система крафта и размещения 3D-мебели |
| `TwilightHub` | `1.0.0` | `1.21` | Единый навигационный хаб и энциклопедия рецептов TwilightFox |
| `TwilightProfessions` | `1.0.0` | `1.21` | Кузнечное дело, расширенное зельеварение и кастомное зачарование |
| `TwilightRaces` | `1.0.0` | `1.21` | Система рас сервера TwilightFox |
| `TwilightResourceWorld` | `1.0.0` | `1.21` | Отдельный ресурсный мир 10000x10000 с вайпом |
| `TwilightShop` | `1.0.0` | `1.21` | Экономика и GUI-магазин сервера TwilightFox |

## Сборка всех плагинов

Для массовой компиляции всех модулей в единую директорию `dist/` выполните:

```bash
python build_all.py
```

### Требования к окружению
* **Java Development Kit (JDK) 21** или выше
* **Python 3.10+**
* **Gradle** или **Maven** (поддерживаются встроенные `gradlew.bat` / `pom.xml`)

## Локальное тестирование

Собранные `.jar` файлы из папки `dist/` автоматически копируются в `C:\Projects\minecraft_test_server\plugins` при запуске `start_server.bat`.

## 📂 Архитектура проекта

```text
TwilightFox-Plugins/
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
└── README.md
```

# 🍺 TwilightBreweryAddon

[![PaperMC](https://shields.io)](https://papermc.io)
[![Java](https://shields.io)](https://adoptium.net)
[![Build](https://shields.io)](https://gradle.org)
[![License](https://shields.io)](LICENSE)

[🇷🇺 Русская версия (README.ru.md)](README.ru.md)

**TwilightBreweryAddon** is an immersive **Minecraft PaperMC 1.21+** brewing plugin that brings interactive cauldron alchemy, 3D Display Entity holograms, stirring minigames, custom recipe books, and unique drink effects to your server.

---

## ✨ Features

- **Interactive Cauldron Brewing (`CauldronState`, `CauldronStirManager`):** Toss ingredients into a heated water cauldron, stir with a stick/spoon, and track brewing progress in real time.
- **3D World Widgets & Holograms (`CauldronWorldWidget`, `CauldronHoloFormatter`):** Crisp, packet-free 3D `TextDisplay` / `ItemDisplay` floating interfaces showing ingredients, temperature/time, and live recipe hints (`RecipeHintMatcher`).
- **Brewing Minigames (`BrewMinigameManager`, `BrewMinigameListener`):** Engaging timing and stirring challenges that influence drink quality and potency.
- **Custom Drinks & Special Effects (`CustomDrinkRegistry`, `DrinkItemFactory`, `DrinkSpecialEffects`):** Rich registry of custom beverages with unique potion combinations, particle animations (`CauldronAnimations`), and custom consumption effects (`DrinkConsumeListener`).
- **In-Game Recipe Book (`BrewBookFactory`):** Automatically generated written guidebooks detailing discovered recipes, ingredients, and brewing tips.

---

## 🧪 How Brewing Works

1. **Prepare a Cauldron:** Place a cauldron over a heat source (campfire, fire, magma block, or lava) and fill it with water.
2. **Add Ingredients:** Drop or right-click ingredients into the cauldron (`CustomDrinkRegistry`).
3. **Follow 3D Hologram Hints:** Watch the floating `CauldronWorldWidget` above the cauldron for ingredient matching (`RecipeHintMatcher`) and timers.
4. **Stir & Play the Minigame:** Stir the brew (`CauldronStirManager`) and complete interactive minigame prompts (`BrewMinigameManager`) to maximize drink quality.
5. **Bottle & Enjoy:** Collect the finished beverage with glass bottles and experience custom visual and gameplay effects (`DrinkSpecialEffects`).

---

## 📜 Commands & Permissions

| Command | Description | Permission | Default |
| :--- | :--- | :--- | :--- |
| `/brewery` / `/tba` | Main plugin command & help menu | `twilightbrewery.use` | `true` |
| `/tba book` | Receive the Twilight Brewery Recipe Book | `twilightbrewery.book` | `true` |
| `/tba give <player> <drink> [amount]` | Give a custom brewed drink to a player | `twilightbrewery.admin` | `op` |
| `/tba list` | View all registered custom drinks | `twilightbrewery.list` | `true` |
| `/tba reload` | Reload `config.yml` and drink recipes | `twilightbrewery.admin` | `op` |

---

## 🛠️ Building from Source

1. Ensure **JDK 21** is installed.
2. Clone the repository:
   git clone https://github.com
   cd TwilightBreweryAddon
3. Build the plugin JAR using Gradle:
   ./gradlew build
4. Copy the compiled JAR from `build/libs/` into your PaperMC `plugins/` directory and restart the server.

---

## 📄 License

Distributed under the **MIT License**. See [LICENSE](LICENSE) for details.

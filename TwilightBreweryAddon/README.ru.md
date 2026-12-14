# 🍺 TwilightBreweryAddon

[![PaperMC](https://shields.io)](https://papermc.io)
[![Java](https://shields.io)](https://adoptium.net)
[![Build](https://shields.io)](https://gradle.org)
[![License](https://shields.io)](LICENSE)

[🇬🇧 English version (README.md)](README.md)

**TwilightBreweryAddon** — это атмосферный плагин для **Minecraft PaperMC 1.21+**, добавляющий интерактивное зельеварение и пивоварение в котлах, 3D-голограммы на базе Display Entities, мини-игры при помешивании, внутриигровую книгу рецептов и уникальные эффекты напитков.

---

## ✨ Возможности

- **Интерактивная варка в котле (`CauldronState`, `CauldronStirManager`):** закидывайте ингредиенты в нагретый котёл с водой, помешивайте варево и отслеживайте процесс в реальном времени.
- **3D-виджеты и голограммы (`CauldronWorldWidget`, `CauldronHoloFormatter`):** плавные 3D-интерфейсы на `TextDisplay` / `ItemDisplay` над котлом без сторонних зависимостей, отображающие состав, таймер и подсказки по рецептам (`RecipeHintMatcher`).
- **Мини-игры при варке (`BrewMinigameManager`, `BrewMinigameListener`):** интерактивные испытания на реакцию и помешивание, влияющие на качество и силу напитка.
- **Кастомные напитки и спецэффекты (`CustomDrinkRegistry`, `DrinkItemFactory`, `DrinkSpecialEffects`):** богатый реестр авторских напитков с частицами (`CauldronAnimations`) и уникальными эффектами при употреблении (`DrinkConsumeListener`).
- **Книга рецептов (`BrewBookFactory`):** выдаваемая в игре книга-справочник с описанием рецептов, ингредиентов и советов по приготовлению.

---

## 🧪 Как работает варка

1. **Подготовьте котёл:** установите котёл над источником тепла (костёр, огонь, блок магмы или лава) и наполните его водой.
2. **Добавьте ингредиенты:** бросьте нужные предметы в котёл или используйте ПКМ (`CustomDrinkRegistry`).
3. **Следите за 3D-голограммой:** парящий виджет `CauldronWorldWidget` покажет подходящие рецепты (`RecipeHintMatcher`) и время готовности.
4. **Помешивайте и проходите мини-игру:** перемешивайте зелье (`CauldronStirManager`) и вовремя нажимайте в мини-игре (`BrewMinigameManager`) для получения напитка высшего качества.
5. **Разлейте по бутылкам:** соберите готовый напиток пустыми пузырьками и оцените визуальные и игровые эффекты (`DrinkSpecialEffects`).

---

## 📜 Команды и права (Permissions)

| Команда | Описание | Право (Permission) | По умолчанию |
| :--- | :--- | :--- | :--- |
| `/brewery` / `/tba` | Главная команда и меню справки | `twilightbrewery.use` | `true` |
| `/tba book` | Получить книгу рецептов Twilight Brewery | `twilightbrewery.book` | `true` |
| `/tba give <игрок> <напиток> [кол-во]` | Выдать кастомный напиток игроку | `twilightbrewery.admin` | `op` |
| `/tba list` | Показать список всех доступных напитков | `twilightbrewery.list` | `true` |
| `/tba reload` | Перезагрузить `config.yml` и рецепты | `twilightbrewery.admin` | `op` |

---

## 🛠️ Сборка из исходников

1. Убедитесь, что установлена **JDK 21**.
2. Клонируйте репозиторий:
   git clone https://github.com
   cd TwilightBreweryAddon
3. Соберите JAR-файл плагина с помощью Gradle:
   ./gradlew build
4. Скопируйте готовый файл из `build/libs/` в папку `plugins/` вашего сервера PaperMC 1.21+ и перезапустите сервер.

---

## 📄 Лицензия

Распространяется под лиценей **MIT License**. Подробнее см. в файле [LICENSE](LICENSE).

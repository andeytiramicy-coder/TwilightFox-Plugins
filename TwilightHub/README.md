# TwilightHub

**Стек:** `Java 21 • PaperMC Plugin (Gradle)`

Центральный навигационный хаб-плагин и конфигуратор прав для проекта **TwilightFox**. Объединяет все игровые системы в едином GUI-меню («Компас Сумерек»), энциклопедии крафтов и шаблоне привилегий **LuckPerms**.

---

## 🧩 Реализованный функционал по ТЗ TwilightFox

### 1. Единая навигация по системам (`HubGuiManager`, `HubListener`, `config.yml`)
* **Компас Сумерек** — выдаётся игрокам при первом входе (слот `8` по умолчанию), защищён от выбрасывания и перемещения без прав администратора.
* **Главное меню (`/menu`)**:
  * **Расы и способности (`/race`)** — доступ к системе 28+ поэтапно открываемых рас и активным навыкам (`Shift + F`).
  * **Реликвии и Артефакты (`/artifacts`)** — просмотр и настройка артефактов с расширенными атрибутами.
  * **Ремёсла и закалка (`/prof`, `/forge`)** — переход к Кузнечному делу, Зельеварению и Столу кастомных чар (`/enchantcustom`).
  * **Таверна и Brewery (`/brewery`)** — авторские напитки и интерактивная варка.
  * **Магазин сервера (`/shop`)** — экономика, ресурсы и фермерская еда.
  * **Ресурсный мир (`/resource`)** — телепортация в отдельный добывающий мир размером `10 000 × 10 000` блоков с регулярным сбросом.
  * **Ивенты TwilightFox (`/twevent info`)** — информация о текущих серверных событиях.
  * **Энциклопедия крафтов (`/recipes`)** — наглядные схемы рецептов невидимых рамок, блоков света, усложнённого Кристалла смены расы и 3D-мебели.

### 2. Интеграция с LuckPerms (`LuckPermsSetupManager`, `luckperms_groups.yml`)
* Иерархия донат-групп и персонала с наследованием и весами (`weight`):
  * `default` (вес `10`) → `fox` (`20`) → `shadow` (`30`) → `twilight` (`40`) → `legend` (`50`);
  * Персонал: `helper` (`70`) → `moder` (`80`) → `admin` (`100`).
* Включает права и лимиты для всех модулей проекта (`twilightraces`, `twilightprof`, `twilightbrewery`, `twilightartifacts`, `twilightresource`, `twilightcrafts`, `twilightfurniture`, `twilightshop`, `twilightevents`).
* Поддерживает как прямое применение команд в установленный плагин LuckPerms, так и экспорт готового списка команд в `plugins/TwilightHub/luckperms_setup.txt`.

---

## ⌨️ Команды и права

| Команда | Описание | Право |
| :--- | :--- | :--- |
| `/menu` | Открыть главное навигационное меню TwilightFox | `twilighthub.use` (доступно всем) |
| `/menu compass` | Получить «Компас Сумерек» в инвентарь | `twilighthub.use` |
| `/recipes` | Открыть энциклопедию кастомных крафтов и 3D-мебели | `twilighthub.use` |
| `/twilighthub reload` | Перезагрузить `config.yml`, `luckperms_groups.yml` и меню | `twilighthub.admin` |
| `/twilighthub lpapply` | Применить группы, префиксы, веса и права из `luckperms_groups.yml` в LuckPerms | `twilighthub.admin` |
| `/twilighthub lpexport` | Выгрузить список консольных команд LuckPerms в `luckperms_setup.txt` | `twilighthub.admin` |

---

## ⚙️ Сборка и установка

1. Соберите `.jar` через Gradle Wrapper:
   ```bash
   gradlew.bat build
   ```
   Итоговый файл появится в `build/libs/` (и автоматически скопируется в `C:\Projects\ready_plugins` при сборке через `jar_builder.py`).
2. Поместите `TwilightHub-1.0.0.jar` в папку `plugins/` сервера Paper 1.21+.
3. После запуска выполните `/twilighthub lpapply` (при установленном LuckPerms) для автоматической настройки всех групп и привилегий.

## 📂 Архитектура проекта

```text
TwilightHub/
├── bin/
│   └── main/
│       ├── ru/
│       │   └── twilightfox/
│       │       └── hub/
│       │           ├── HubListener.class
│       │           └── TwilightHubPlugin.class
│       ├── config.yml
│       └── plugin.yml
├── src/
│   └── main/
│       ├── java/
│       │   └── ru/
│       │       └── twilightfox/
│       │           └── hub/
│       │               ├── HubGuiManager.java
│       │               ├── HubListener.java
│       │               ├── LuckPermsSetupManager.java
│       │               └── TwilightHubPlugin.java
│       └── resources/
│           ├── config.yml
│           ├── luckperms_groups.yml
│           └── plugin.yml
├── build.gradle.kts
├── README.md
└── settings.gradle.kts
```

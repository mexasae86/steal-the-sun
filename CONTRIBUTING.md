# Как участвовать: тестируем пак локально через Prism Launcher

Так можно играть в пак прямо из этого репо, и то, что ты тестируешь, в точности совпадает с твоей веткой. В первый раз это занимает около 15 минут. Дальше каждый запуск сам подтягивает свежую версию пака.

Как мы работаем (доска, ветки, PR) — в [CLAUDE.md](CLAUDE.md) и [docs/PLAN.md](docs/PLAN.md).

## Язык

С 10.12.2026 issues, PR, комментарии и документацию в этом репо пишем **по-русски**. Термины и названия остаются на английском: названия модов, ID предметов и блоков, имена файлов, команды (`packwiz` и т.д.), код, labels вроде `pillar:war`, названия milestones и ники. ID задачи в заголовке issue (`P1:`, `W3:`) и строка "How to test" тоже остаются как есть.

## Что нужно

| Инструмент | Зачем | Где взять |
|---|---|---|
| [Prism Launcher](https://prismlauncher.org/) | Запускает игру и вызывает установщик packwiz перед каждым запуском | prismlauncher.org |
| Java 21 | Нужна для Minecraft 1.21.1 | Пусть Prism скачает сам (Settings → Java → Auto-detect / Download) или поставь [Temurin 21](https://adoptium.net/) |
| [Git](https://git-scm.com/) | Чтобы клонировать репо | git-scm.com |
| [packwiz](https://packwiz.infra.link/) | Только если ты редактируешь пак (чтобы просто играть, не нужен) | `go install github.com/packwiz/packwiz@latest` или сборка из [GitHub Actions](https://github.com/packwiz/packwiz/actions) |
| [packwiz-installer-bootstrap.jar](https://github.com/packwiz/packwiz-installer-bootstrap/releases) | Prism запускает его перед стартом, чтобы синхронизировать моды | GitHub releases |

Java в твоем `PATH` не важна: Prism использует свою Java для каждого инстанса. Проверь, что в Settings → Java инстанса стоит Java 21.

## 1. Клонируй репо

```powershell
git clone https://github.com/mexasae86/steal-the-sun.git
cd steal-the-sun
```

Убедись через `git pull`, что ты на свежем `main` (или на своей ветке задачи). Старый пак 0.3.1 лежит в `archive/0.3.1`; не раздавай его случайно.

## 2. Создай инстанс в Prism

1. В Prism: **Add Instance → Vanilla**, версия **1.21.1**, назови `Steal The Sun`.
2. Открой страницу **Version** инстанса → **Install Loader → NeoForge** и выбери точную версию из [`pack.toml`](pack.toml), раздел `[versions] neoforge` (сейчас `21.1.233`).
3. Правый клик по инстансу → **Folder**, открой папку `minecraft` (в некоторых версиях `.minecraft`) и положи туда `packwiz-installer-bootstrap.jar`.
4. **Settings → Custom commands** инстанса: поставь галочку и впиши в **Pre-launch command** один из вариантов ниже.
5. **Settings → Java** инстанса: дай минимум 6 GB памяти (с 8 GB комфортно).

## 3. Выбери, откуда берется пак

### Вариант A: твое локальное репо (для тех, кто редактирует пак)

Pre-launch command:

```
"$INST_JAVA" -jar packwiz-installer-bootstrap.jar http://localhost:8080/pack.toml
```

Перед запуском раздай пак из папки репо и оставь окно открытым:

```powershell
packwiz refresh
packwiz serve
```

`packwiz serve` раздает ту папку, в которой его запустили. Если у тебя несколько клонов, запускай в том, где открыта твоя текущая ветка. Порт 8080 одновременно может занимать только один `packwiz serve`, так что останови старый (Ctrl+C), прежде чем запускать новый.

### Вариант B: прямо с GitHub (для тестеров, packwiz не нужен)

Pre-launch command для `main`:

```
"$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/mexasae86/steal-the-sun/main/pack.toml
```

Чтобы проверить чужую ветку, замени `main` на название ветки. Raw-файлы GitHub могут кешироваться несколько минут после push, так что подожди немного, если свежее изменение не появилось.

## 4. Запусти и проверь, что все работает

Нажми **Launch**. Появится маленькое окно packwiz, скачает моды, потом запустится игра.

- В папке инстанса есть `minecraft/packwiz.json`, а в `minecraft/mods/` лежат jar-файлы пака.
- В игре кнопка **Mods** на главном экране показывает моды пака (как минимум KubeJS и Rhino).

## Если что-то не так

| Симптом | Причина и решение |
|---|---|
| Игра запускается без модов | Установщик не завершился. Проверь, что `packwiz serve` запущен и URL в pre-launch правильный. В Prism включи **Settings → Miscellaneous → Log pre/post output** инстанса (или посмотри лог инстанса), чтобы увидеть, что вывел установщик. |
| "Please go to curseforge.com … and save this file" | Мод с CurseForge запрещает сторонние загрузки. Скачай этот файл вручную в `minecraft/mods/` с точно тем именем, которое он просит, и запусти снова. При добавлении модов бери версию с Modrinth, чтобы этого избежать. |
| `listen tcp :8080: bind: Only one usage…` | Уже запущен другой `packwiz serve`. Закрой его (Ctrl+C в его окне) или найди в диспетчере задач как `packwiz.exe`. |
| Ставится не та версия пака | Ты раздаешь не тот клон или не ту ветку. Проверь `version` в раздаваемом `pack.toml` на http://localhost:8080/pack.toml. |
| Ошибки index/hash | Кто-то отредактировал файл без `packwiz refresh`. Запусти его, закоммить `index.toml`, раздай снова. |
| Ошибка версии Java при запуске | **Settings → Java** инстанса указывает на Java 8 или 17. Выбери там Java 21. |

## Когда меняешь пак

- Моды добавляй только через `packwiz modrinth add <slug>` или `packwiz curseforge add <slug>`. Не пиши `.pw.toml` руками и не коммить raw jars (исключения записываются в [docs/LOCAL-PATCHES.md](docs/LOCAL-PATCHES.md)).
- После любой ручной правки отслеживаемого файла запусти `packwiz refresh` и закоммить `index.toml`. Иначе CI упадет.
- KubeJS отлаживай в игре через `/kubejs reload` или `/reload`, а не перезапуском.
- Никогда не коммить экспорты `*.zip` и никогда не правь руками инстанс лаунчера или живой сервер: источник правды — репо.
- В каждом PR есть строка "How to test" и строка в [CHANGELOG.md](CHANGELOG.md).

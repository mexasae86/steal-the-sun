# Как участвовать: тестируем пак локально через Prism Launcher

Так можно играть в пак прямо из этого репо, и то, что ты тестируешь, в точности совпадает с твоей веткой. В первый раз это занимает около 15 минут. Дальше каждый запуск сам подтягивает свежую версию пака.

Как мы работаем (доска, ветки, PR) — в [CLAUDE.md](CLAUDE.md) и [docs/PLAN.md](docs/PLAN.md).

## Язык

Issues, PR, комментарии и документацию в этом репо пишем **по-русски**. Термины и названия остаются на английском: названия модов, ID предметов и блоков, имена файлов, команды (`packwiz` и т.д.), код, labels вроде `pillar:war`, названия milestones и ники. ID задачи в заголовке issue (`P1:`, `W3:`) и строка "How to test" тоже остаются как есть.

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
2. Открой страницу **Version** инстанса → **Install Loader → NeoForge** и выбери точную версию из [`pack.toml`](pack.toml), раздел `[versions] neoforge` (сейчас `21.1.268`).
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
- В игре кнопка **Mods** на главном экране показывает моды пака (например, Create, JEI и KubeJS).

## 5. Локальный выделенный сервер

Нужен, чтобы проверить то, чего не видно в одиночной игре: команды, приваты, войну, торговлю между игроками и падения, которые бывают только на сервере. Команды ниже — для PowerShell. На Linux и macOS вместо `run.bat` запускай `./run.sh`.

Для сервера нужна Java 21 в `PATH`: проверь через `java -version`. Java, которую скачал Prism, здесь не подходит, поставь [Temurin 21](https://adoptium.net/).

1. Создай папку **вне репо**, иначе `packwiz` затянет файлы сервера в индекс пака:
   ```powershell
   mkdir ~\sts-server
   cd ~\sts-server
   ```
2. Скачай [установщик NeoForge 21.1.268](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-installer.jar) (версия должна совпадать с [`pack.toml`](pack.toml)), положи его в эту папку и поставь сервер:
   ```powershell
   java -jar neoforge-21.1.268-installer.jar --install-server
   ```
3. Положи туда же `packwiz-installer-bootstrap.jar` и скачай серверные моды пака:
   ```powershell
   java -jar packwiz-installer-bootstrap.jar -g -s server https://raw.githubusercontent.com/mexasae86/steal-the-sun/main/pack.toml
   ```
   Для другой ветки замени `main` на ее название. Для локального репо запусти в нем `packwiz serve` и укажи `http://localhost:8080/pack.toml`. Повторяй эту команду перед каждым тестом: она обновляет моды.
4. Если в [`server-overrides/`](server-overrides/) есть файлы кроме README, скопируй их поверх папки сервера.
5. Запусти сервер первый раз: `.\run.bat nogui`. Он создаст `eula.txt` и остановится. Прочитай [EULA](https://aka.ms/MinecraftEULA) и, если согласен, поставь `eula=true`.
6. Создай рядом файл `server.properties` с двумя строками (остальное сервер допишет сам):
   ```properties
   online-mode=false
   server-ip=127.0.0.1
   ```
   `online-mode=false` — как на нашем exaroton. В этом режиме сервер не проверяет аккаунты, поэтому `server-ip` пускает только игроков с твоего компьютера. Если зовешь друга по локальной сети, убери `server-ip`.
7. Память задается в `user_jvm_args.txt`: добавь в конец файла **с новой строки** `-Xmx6G`.
8. Запусти `.\run.bat nogui` еще раз и дождись строки `Done (...)! For help, type "help"`.
9. В игре: **Multiplayer → Direct Connection → `localhost`**.
10. Права админа: `op <ник>` в консоли сервера, **когда игрок уже зашел**. В offline mode `op` до первого входа записывает ник маленькими буквами, поэтому игрок с большой буквой в нике прав не получит.
11. Останавливай сервер командой `stop`.

**Два игрока на одном компьютере.** Сделай копию инстанса в Prism и запусти вторую через **Launch Offline** с другим ником. Обоим клиентам и серверу нужна память, поэтому на 16 GB может быть тесно.

**Ветка `alpha1`.** Сделай для нее отдельную папку сервера. На шаге 3 установщик остановится и покажет ссылку на Midgard: скачай `midgard-1.1-1.21.1.jar`, положи в `mods/` (папку создай сам) и повтори шаг 3. До первого запуска мира добавь в `server.properties`:

```properties
level-type=midgard\:midgard
level-seed=1102
```

После теста проверь `logs/latest.log` и `logs/kubejs/server.log` на новые ошибки.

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

# Деплой на exaroton

На exaroton нельзя запустить свой стартовый скрипт, поэтому `packwiz-installer` работает не на сервере, а в GitHub Actions. Workflow `.github/workflows/deploy-exaroton.yml` собирает серверный пак, кладет сверху `server-overrides/` и заливает изменения на сервер через [API exaroton](https://developers.exaroton.com/). Скрипт: `scripts/exaroton-deploy/deploy.mjs` (npm `exaroton`).

Деплой идет на общий тестовый сервер `stealthesunsmp` (`stealthesunsmp.exaroton.me`), его владелец — mexas. На сервер попадают только серверные моды, поэтому в папке `mods/` их меньше, чем в репо. Если пак не менялся, план показывает «залить 0 файлов», это нормально.

Проверено 16 дек 2026 (#93, M4): API заливает файлы на **выключенный** сервер, в том числе jar 18 MB и файл 60 MB. Ключ работает и через Share Access, владелец сервера для этого не нужен.

## Настройка один раз (mexas, владелец репо)

1. Тот, у кого есть доступ к серверу с правом `Files`, создает API key: [exaroton.com/account/api-keys](https://exaroton.com/account/api-keys/) → Add. Лучше Limited access: только сервер `stealthesunsmp`, разрешения **Start** (в API это `server`, нужно, чтобы читать статус сервера) и **Files**. Сам скрипт сервер не запускает. Без срока действия или с длинным сроком.
2. Репо → Settings → Secrets and variables → Actions → New repository secret: имя `EXAROTON_TOKEN`, значение = ключ. Ключ никуда больше не вставлять: ни в чат, ни в файлы репо.
3. (Необязательно) Variable `EXAROTON_SERVER_ID`, если сервер сменится. По умолчанию `nfPjQkVwPf7wdgvr` (`stealthesunsmp`).
4. В панели exaroton → Software → NeoForge выбрать `1.21.1 (268)`, то есть NeoForge 21.1.268. Эта же версия стоит в `pack.toml` (`[versions] neoforge`). exaroton дает только последний билд для 1.21.1, поэтому пак держим на той версии, что есть в панели. Версию NeoForge workflow не меняет.

## Автоматический деплой

Каждый merge в `main`, который меняет `pack.toml`, `index.toml`, `mods/`, `config/`, `kubejs/` или `server-overrides/`, сразу запускает настоящий деплой. Изменения только в документации его не запускают.

- **Перед merge останови сервер** и не запускай его, пока workflow не стал зеленым.
- Если сервер работал, деплой падает с ошибкой и ничего не меняет. Останови сервер и запусти workflow вручную: `ref` = `main`, `dry_run` выключен.
- **После деплоя** запусти сервер и пройди smoke test: `docs/SMOKE-TEST.md`.

## Как задеплоить вручную или по tag

1. Останови сервер в панели (статус Offline или Crashed). Если он работает, workflow ничего не меняет и падает с ошибкой.
2. Сначала посмотри план: Actions → **Deploy to exaroton** → Run workflow, `ref` = tag или ветка, `dry_run` включен. В логе шага Deploy видно, какие файлы будут залиты (`+`) и удалены (`-`).
3. Настоящий деплой: поставь tag на коммит в `main` и запушь его:
   ```
   git tag v0.1.1 && git push origin v0.1.1
   ```
   Без клона репо то же самое делается в браузере: [новый release](https://github.com/mexasae86/steal-the-sun/releases/new) → впиши новый tag → **Create new tag**, Target `main` → **Set as a pre-release** → **Publish release**. Или запусти workflow вручную с выключенным `dry_run`.
4. **Не запускай сервер, пока workflow не стал зеленым.** Запуск закрывает доступ к файлам, и деплой обрывается на середине (так было 16 дек с v0.1.0: сервер упал без половины модов).
5. Запусти сервер в панели и пройди smoke test: `docs/SMOKE-TEST.md`.

## Если деплой оборвался

Останови сервер и запусти деплой еще раз (Actions → Deploy to exaroton → Run workflow, `ref` = тот же tag или `main`, `dry_run` выключен). Скрипт продолжит с того места, где остановился: уже залитые файлы не заливаются заново.

## Что скрипт трогает

- На сервере лежит `.steal-the-sun-deploy.json`: sha256 каждого файла, который залил деплой. Заливаются только файлы с другим hash, удаляются файлы, которых больше нет в паке.
- `mods/` и папки скриптов KubeJS (`kubejs/startup_scripts`, `server_scripts`, `client_scripts`, `assets`, `data`) целиком принадлежат паку: файлы, которых нет в паке, удаляются, даже если их положили руками. Так убираются старые моды и скрипты 0.4. `kubejs/config` и `config/` не чистятся.
- `world/`, логи, `server.properties` и все остальное, чего нет в паке и в `server-overrides/`, не трогается.
- Если на сервере правили файлы руками (так делать нельзя, см. CLAUDE.md, правило 6), запусти workflow с `force`: он заново зальет все файлы пака.
- Сервер скрипт не запускает и не останавливает, кредиты не тратятся.

## Проверка скрипта

```
cd scripts/exaroton-deploy && npm ci && npm test
```

Тесты гоняют логику на сервере в памяти, без сети и без ключа.

# Деплой на exaroton

На exaroton нельзя запустить свой стартовый скрипт, поэтому `packwiz-installer` работает не на сервере, а в GitHub Actions. Workflow `.github/workflows/deploy-exaroton.yml` собирает серверный пак, кладет сверху `server-overrides/` и заливает изменения на сервер через [API exaroton](https://developers.exaroton.com/). Скрипт: `scripts/exaroton-deploy/deploy.mjs` (npm `exaroton`).

Проверено 16 дек 2026 (#93, M4): API заливает файлы на **выключенный** сервер, в том числе jar 18 MB и файл 60 MB. Ключ работает и через Share Access, владелец сервера для этого не нужен.

## Настройка один раз (mexas, владелец репо)

1. Тот, у кого есть доступ к серверу с правом `Files`, создает API key: [exaroton.com/account/api-keys](https://exaroton.com/account/api-keys/) → Add. Лучше Limited access: только сервер `stealthesunsmp`, разрешения `Files` и чтение статуса сервера. Без срока действия или с длинным сроком.
2. Репо → Settings → Secrets and variables → Actions → New repository secret: имя `EXAROTON_TOKEN`, значение = ключ. Ключ никуда больше не вставлять: ни в чат, ни в файлы репо.
3. (Необязательно) Variable `EXAROTON_SERVER_ID`, если сервер сменится. По умолчанию `nfPjQkVwPf7wdgvr` (`stealthesunsmp`).
4. В панели exaroton → Software → NeoForge выбрать `1.21.1 (268)`, то есть NeoForge 21.1.268. Эта же версия стоит в `pack.toml` (`[versions] neoforge`). exaroton дает только последний билд для 1.21.1, поэтому пак держим на той версии, что есть в панели. Версию NeoForge workflow не меняет.

## Как задеплоить

1. Останови сервер в панели. Если он не выключен, workflow ничего не меняет и падает с ошибкой.
2. Сначала посмотри план: Actions → **Deploy to exaroton** → Run workflow, `ref` = tag или ветка, `dry_run` включен. В логе шага Deploy видно, какие файлы будут залиты (`+`) и удалены (`-`).
3. Настоящий деплой: поставь tag на коммит в `main` и запушь его:
   ```
   git tag v0.1.0 && git push origin v0.1.0
   ```
   Или запусти workflow вручную с выключенным `dry_run`.
4. Запусти сервер в панели, проверь `logs/latest.log` и зайди в игру.

## Что скрипт трогает

- На сервере лежит `.steal-the-sun-deploy.json`: sha256 каждого файла, который залил деплой. Заливаются только файлы с другим hash, удаляются файлы, которых больше нет в паке.
- `mods/` целиком принадлежит паку: jar, которых нет в паке, удаляются, даже если их положили руками. Это нужно в первый раз, чтобы убрать старые моды 0.4.
- `world/`, логи, `server.properties` и все остальное, чего нет в паке и в `server-overrides/`, не трогается.
- Если на сервере правили файлы руками (так делать нельзя, см. CLAUDE.md, правило 6), запусти workflow с `force`: он заново зальет все файлы пака.
- Сервер скрипт не запускает и не останавливает, кредиты не тратятся.

## Проверка скрипта

```
cd scripts/exaroton-deploy && npm ci && npm test
```

Тесты гоняют логику на сервере в памяти, без сети и без ключа.

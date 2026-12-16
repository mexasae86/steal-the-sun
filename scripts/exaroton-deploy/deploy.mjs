#!/usr/bin/env node
// Деплой собранного серверного пака на exaroton через API.
// Использование: node deploy.mjs --dir <папка со сборкой> [--dry-run] [--force]
// --force заливает все файлы заново, не глядя на манифест (если на сервере что-то правили руками).
// Переменные окружения: EXAROTON_TOKEN (секрет), EXAROTON_SERVER_ID.
//
// Логика:
// - На сервере лежит манифест MANIFEST_PATH: sha256 каждого файла, который залил этот скрипт.
// - Заливаются файлы, у которых hash отличается от манифеста или которых нет на сервере.
// - Удаляются файлы из манифеста, которых больше нет в сборке.
// - Папки из OWNED_DIRS (mods/ и папки скриптов KubeJS) целиком принадлежат паку: лишние файлы в них удаляются,
//   даже если их залили руками. Остальные папки (world/, logs/ и т.д.) не трогаются.
// - Сервер должен быть выключен. Скрипт никогда его не запускает.

import { createHash } from 'node:crypto';
import { createReadStream } from 'node:fs';
import { readdir, readFile, stat } from 'node:fs/promises';
import path from 'node:path';
import { parseArgs } from 'node:util';

export const MANIFEST_PATH = '.steal-the-sun-deploy.json';
// Папки, которые целиком принадлежат паку: все, чего нет в паке, удаляется.
// Папки скриптов KubeJS тоже: старые скрипты 0.4 на сервере роняли запуск.
// kubejs/config и kubejs/exported не трогаем: их пишет сам KubeJS.
export const OWNED_DIRS = [
  'mods',
  'kubejs/startup_scripts',
  'kubejs/server_scripts',
  'kubejs/client_scripts',
  'kubejs/assets',
  'kubejs/data',
];
// Файлы packwiz-installer, которые не нужны на сервере.
export const SKIP_FILES = new Set(['packwiz-installer.jar', 'packwiz-installer-bootstrap.jar', 'packwiz.json']);

export async function hashFile(file) {
  const h = createHash('sha256');
  for await (const chunk of createReadStream(file)) h.update(chunk);
  return h.digest('hex');
}

export async function scanLocal(root) {
  const out = new Map(); // relPath -> { abs, sha256, size }
  async function walk(dir) {
    for (const e of await readdir(dir, { withFileTypes: true })) {
      const abs = path.join(dir, e.name);
      const rel = path.relative(root, abs).split(path.sep).join('/');
      if (e.isDirectory()) await walk(abs);
      else if (e.isFile() && !SKIP_FILES.has(rel)) {
        out.set(rel, { abs, sha256: await hashFile(abs), size: (await stat(abs)).size });
      }
    }
  }
  await walk(root);
  return out;
}

// remote: { manifest: {rel: sha256}, owned: Set(rel) } -> plan
export function makePlan(local, remote, force = false) {
  const upload = [];
  const del = new Set();
  for (const [rel, f] of local) {
    const inOwned = OWNED_DIRS.some((d) => rel.startsWith(d + '/'));
    const missingRemote = inOwned && !remote.owned.has(rel);
    if (force || remote.manifest[rel] !== f.sha256 || missingRemote) upload.push(rel);
  }
  for (const rel of Object.keys(remote.manifest)) if (!local.has(rel)) del.add(rel);
  for (const rel of remote.owned) if (!local.has(rel)) del.add(rel);
  return { upload: upload.sort(), delete: [...del].sort() };
}

const isNotFound = (e) => e && (e.statusCode === 404);

async function withRetry(what, fn, tries = 3) {
  for (let i = 1; ; i++) {
    try { return await fn(); }
    catch (e) {
      if (i >= tries || isNotFound(e)) throw e;
      console.warn(`  повтор ${i}/${tries - 1}: ${what}: ${e.message}`);
      await new Promise((r) => setTimeout(r, 2000 * i));
    }
  }
}

async function listFilesRecursive(server, dir) {
  const out = [];
  let children;
  try { children = await server.getFile(dir).getChildren(); }
  catch (e) { if (isNotFound(e)) return out; throw e; }
  for (const c of children || []) {
    const rel = c.path.replace(/^\/+/, '');
    if (c.isDirectory) out.push(...await listFilesRecursive(server, rel));
    else out.push(rel);
  }
  return out;
}

export async function readRemote(server) {
  let manifest = {};
  try { manifest = JSON.parse(await server.getFile(MANIFEST_PATH).getContent()).files || {}; }
  catch (e) { if (!isNotFound(e)) throw e; }
  const owned = new Set();
  for (const d of OWNED_DIRS) for (const rel of await listFilesRecursive(server, d)) owned.add(rel);
  return { manifest, owned };
}

async function ensureDir(server, dir, known) {
  if (!dir || dir === '.' || known.has(dir)) return;
  await ensureDir(server, path.posix.dirname(dir), known);
  try {
    const info = await server.getFile(dir).getInfo();
    if (!info.isDirectory) throw new Error(`${dir} на сервере не папка`);
  } catch (e) {
    if (!isNotFound(e)) throw e;
    await withRetry(`mkdir ${dir}`, () => server.getFile(dir).createAsDirectory());
  }
  known.add(dir);
}

// Загрузка файла через PUT с Buffer. File.upload() из npm `exaroton` 2.2.0 шлет stream
// без `duplex: 'half'` и падает в Node 22 ("duplex option is required when sending a body").
export function makeUploader(serverId, token) {
  return async (rel, abs) => {
    const url = `https://api.exaroton.com/v1/servers/${serverId}/files/data/${rel.replace(/[^/]+/g, encodeURIComponent)}`;
    const res = await fetch(url, {
      method: 'PUT',
      headers: { authorization: `Bearer ${token}`, 'content-type': 'application/octet-stream', 'user-agent': 'steal-the-sun-deploy' },
      body: await readFile(abs),
    });
    if (!res.ok) {
      let msg = `HTTP ${res.status}`;
      try { msg = (await res.json()).error || msg; } catch {}
      throw Object.assign(new Error(msg), { statusCode: res.status });
    }
  };
}

export async function applyPlan(server, local, remote, plan, upload = (rel, abs) => server.getFile(rel).upload(abs)) {
  const manifest = { ...remote.manifest };
  const dirs = new Set();
  const saveManifest = () => server.getFile(MANIFEST_PATH).putContent(
    JSON.stringify({ updatedAt: new Date().toISOString(), commit: process.env.GITHUB_SHA || null, files: manifest }, null, 2));
  try {
    for (const rel of plan.delete) {
      console.log(`  - ${rel}`);
      try { await withRetry(`delete ${rel}`, () => server.getFile(rel).delete()); }
      catch (e) { if (!isNotFound(e)) throw e; }
      delete manifest[rel];
    }
    for (const rel of plan.upload) {
      const f = local.get(rel);
      console.log(`  + ${rel} (${(f.size / 1048576).toFixed(2)} MB)`);
      await ensureDir(server, path.posix.dirname(rel), dirs);
      await withRetry(`upload ${rel}`, () => upload(rel, f.abs));
      const info = await server.getFile(rel).getInfo();
      if (info.size !== f.size) throw new Error(`${rel}: на сервере ${info.size} байт, локально ${f.size}`);
      manifest[rel] = f.sha256;
    }
  } finally {
    // Пишем манифест даже после ошибки: следующий запуск продолжит с того же места.
    try { await saveManifest(); }
    catch (e) { console.warn(`  манифест не сохранен: ${e.message}`); }
  }
}

async function main() {
  const { values } = parseArgs({ options: { dir: { type: 'string' }, 'dry-run': { type: 'boolean', default: false }, force: { type: 'boolean', default: false } } });
  const token = process.env.EXAROTON_TOKEN;
  const serverId = process.env.EXAROTON_SERVER_ID;
  if (!values.dir || !token || !serverId) {
    console.error('Нужны --dir, EXAROTON_TOKEN и EXAROTON_SERVER_ID');
    process.exit(2);
  }
  const { Client } = await import('exaroton');
  const client = new Client(token);
  client.setUserAgent('steal-the-sun-deploy');
  const server = await client.server(serverId).get();
  console.log(`Сервер: ${server.name} (${server.address}), статус ${server.status}`);
  // CRASHED тоже значит, что сервер не работает и файлы доступны.
  const stopped = [server.STATUS.OFFLINE, server.STATUS.CRASHED];
  if (!values['dry-run'] && !server.hasStatus(stopped)) {
    console.error('Сервер не выключен. Останови его в панели и запусти деплой снова.');
    process.exit(1);
  }
  const local = await scanLocal(values.dir);
  const remote = await readRemote(server);
  const plan = makePlan(local, remote, values.force);
  const mb = plan.upload.reduce((s, r) => s + local.get(r).size, 0) / 1048576;
  console.log(`План: залить ${plan.upload.length} файлов (${mb.toFixed(1)} MB), удалить ${plan.delete.length}, без изменений ${local.size - plan.upload.length}.`);
  if (values['dry-run']) {
    for (const r of plan.delete) console.log(`  - ${r}`);
    for (const r of plan.upload) console.log(`  + ${r}`);
    console.log('Dry run: на сервере ничего не изменено.');
    return;
  }
  try {
    await applyPlan(server, local, remote, plan, makeUploader(serverId, token));
  } catch (e) {
    const now = await server.get().catch(() => null);
    if (now && !now.hasStatus(stopped)) {
      console.error('Сервер запустили во время деплоя, и он закрыл доступ к файлам. Деплой прерван на середине.');
      console.error('Останови сервер (не запускай снова) и запусти деплой еще раз: он продолжит с того же места.');
    }
    throw e;
  }
  console.log('Готово. Теперь можно запускать сервер.');
}

if (import.meta.url === `file://${process.argv[1]}`) {
  main().catch((e) => { console.error(`Ошибка: ${e.message}`); process.exit(1); });
}

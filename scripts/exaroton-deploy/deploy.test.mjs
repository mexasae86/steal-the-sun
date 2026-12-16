import { test } from 'node:test';
import assert from 'node:assert/strict';
import { mkdtemp, mkdir, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { scanLocal, makePlan, readRemote, applyPlan, MANIFEST_PATH } from './deploy.mjs';

// Сервер в памяти с тем же интерфейсом, что у File из npm `exaroton`.
function fakeServer(files = {}) {
  const fs = new Map(Object.entries(files)); // path -> Buffer|'DIR'
  const nf = () => Object.assign(new Error('not found'), { statusCode: 404 });
  const server = {
    fs,
    getFile(p) {
      p = p.replace(/^\/+/, '');
      return {
        path: p,
        async getInfo() {
          if (!fs.has(p)) throw nf();
          const v = fs.get(p);
          return { isDirectory: v === 'DIR', size: v === 'DIR' ? 0 : v.length };
        },
        async getChildren() {
          if (fs.get(p) !== 'DIR') throw nf();
          return [...fs.keys()].filter((k) => path.posix.dirname(k) === p)
            .map((k) => ({ path: '/' + k, isDirectory: fs.get(k) === 'DIR' }));
        },
        async getContent() { if (!fs.has(p)) throw nf(); return fs.get(p).toString(); },
        async putContent(c) { fs.set(p, Buffer.from(c)); },
        async upload(abs) {
          if (!fs.has(path.posix.dirname(p)) && path.posix.dirname(p) !== '.') throw new Error('no parent dir ' + p);
          fs.set(p, await (await import('node:fs/promises')).readFile(abs));
        },
        async delete() { if (!fs.has(p)) throw nf(); fs.delete(p); },
        async createAsDirectory() { fs.set(p, 'DIR'); },
      };
    },
  };
  return server;
}

async function build(tree) {
  const root = await mkdtemp(path.join(tmpdir(), 'deploy-test-'));
  for (const [rel, content] of Object.entries(tree)) {
    await mkdir(path.join(root, path.dirname(rel)), { recursive: true });
    await writeFile(path.join(root, rel), content);
  }
  return root;
}

test('первый деплой: заливает все, чистит mods/, не трогает world/', async () => {
  const server = fakeServer({ mods: 'DIR', 'mods/old-0.4.jar': Buffer.from('x'), world: 'DIR', 'world/level.dat': Buffer.from('w') });
  const dir = await build({ 'mods/a.jar': 'A', 'config/deep/b.toml': 'B', 'packwiz.json': '{}', 'packwiz-installer.jar': 'j' });
  const local = await scanLocal(dir);
  assert.deepEqual([...local.keys()].sort(), ['config/deep/b.toml', 'mods/a.jar']);
  const remote = await readRemote(server);
  const plan = makePlan(local, remote);
  assert.deepEqual(plan, { upload: ['config/deep/b.toml', 'mods/a.jar'], delete: ['mods/old-0.4.jar'] });
  await applyPlan(server, local, remote, plan);
  assert.equal(server.fs.get('mods/a.jar').toString(), 'A');
  assert.equal(server.fs.get('config/deep/b.toml').toString(), 'B');
  assert.ok(!server.fs.has('mods/old-0.4.jar'));
  assert.equal(server.fs.get('world/level.dat').toString(), 'w');
  assert.ok(JSON.parse(server.fs.get(MANIFEST_PATH)).files['mods/a.jar']);
});

test('второй деплой: только изменения и удаления', async () => {
  const server = fakeServer({});
  let dir = await build({ 'mods/a.jar': 'A', 'mods/b.jar': 'B', 'config/c.toml': 'C' });
  let local = await scanLocal(dir); let remote = await readRemote(server);
  await applyPlan(server, local, remote, makePlan(local, remote));

  dir = await build({ 'mods/a.jar': 'A2', 'config/c.toml': 'C' });
  local = await scanLocal(dir); remote = await readRemote(server);
  const plan = makePlan(local, remote);
  assert.deepEqual(plan, { upload: ['mods/a.jar'], delete: ['mods/b.jar'] });
  await applyPlan(server, local, remote, plan);
  assert.deepEqual(makePlan(local, await readRemote(server)), { upload: [], delete: [] });
  assert.ok(!('mods/b.jar' in JSON.parse(server.fs.get(MANIFEST_PATH)).files));
});

test('jar, удаленный из mods/ руками, заливается снова; --force заливает все', async () => {
  const server = fakeServer({});
  const dir = await build({ 'mods/a.jar': 'A', 'config/c.toml': 'C' });
  const local = await scanLocal(dir); let remote = await readRemote(server);
  await applyPlan(server, local, remote, makePlan(local, remote));
  server.fs.delete('mods/a.jar');
  remote = await readRemote(server);
  assert.deepEqual(makePlan(local, remote).upload, ['mods/a.jar']);
  assert.deepEqual(makePlan(local, remote, true).upload, ['config/c.toml', 'mods/a.jar']);
});

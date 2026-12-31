import test from 'node:test';
import assert from 'node:assert/strict';

/**
 * Planning which files a mod selection needs. The failure this guards against:
 * enabling Zoomify installed it without its libraries, and Fabric refused to
 * start the game.
 */

const OUT = new URL('../out/main/services/', import.meta.url).href;
const { planInstall } = await import(`${OUT}modPlan.js`);
const { NoCompatibleBuildError } = await import(`${OUT}modrinthService.js`);

/** A fake Modrinth: id -> required ids, or an Error to throw. */
function catalogue(entries) {
  const calls = [];
  const resolve = async (projectId) => {
    calls.push(projectId);
    const entry = entries[projectId];
    if (entry instanceof Error) throw entry;
    return { projectId, requiredProjects: entry ?? [] };
  };
  return { resolve, calls };
}
const wanted = (id, required = false) => ({ id, name: id.toUpperCase(), projectId: id, required });
const ids = (plan) => plan.mods.map((m) => m.build.projectId).sort();
const notYet = () => new NoCompatibleBuildError('no build yet');

test('follows dependencies transitively and fetches each project once', async () => {
  const { resolve, calls } = catalogue({ zoom: ['config', 'api'], config: ['api', 'lang'] });
  const plan = await planInstall([wanted('api', true), wanted('zoom')], resolve);
  assert.deepEqual(ids(plan), ['api', 'config', 'lang', 'zoom']);
  assert.equal(calls.filter((c) => c === 'api').length, 1);
});

test('survives a dependency cycle', async () => {
  const { resolve } = catalogue({ a: ['b'], b: ['a'] });
  assert.deepEqual(ids(await planInstall([wanted('a')], resolve)), ['a', 'b']);
});

test('skips an optional mod, and its libraries, when one dependency is not ready', async () => {
  const { resolve } = catalogue({ zoom: ['lang', 'config'], config: notYet(), other: [] });
  const plan = await planInstall([wanted('zoom'), wanted('other')], resolve);
  assert.deepEqual(ids(plan), ['other'], 'lang must not be left behind');
  assert.equal(plan.skipped[0].name, 'ZOOM');
});

test('ignores a "required" library that has never had a Fabric build', async () => {
  const { resolve } = catalogue({
    zoom: ['forge-only'],
    'forge-only': new NoCompatibleBuildError('none', false),
  });
  const plan = await planInstall([wanted('zoom')], resolve);
  assert.deepEqual(ids(plan), ['zoom']);
  assert.deepEqual(plan.skipped, []);
});

test('fails when a required mod cannot be installed', async () => {
  const { resolve } = catalogue({ api: notYet() });
  await assert.rejects(() => planInstall([wanted('api', true)], resolve), /no build yet/);
});

test('does not hide network errors as a skip', async () => {
  const { resolve } = catalogue({ zoom: new Error('HTTP 500') });
  await assert.rejects(() => planInstall([wanted('zoom')], resolve), /HTTP 500/);
});

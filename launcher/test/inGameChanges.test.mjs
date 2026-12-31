import test from 'node:test';
import assert from 'node:assert/strict';
import * as fs from 'node:fs';
import * as os from 'node:os';
import * as path from 'node:path';

/**
 * The in-game menu and the launcher edit the same settings. The failure this
 * guards against: the launcher overwriting what was toggled in-game.
 */

const OUT = new URL('../out/main/services/', import.meta.url).href;
const { applyInGameChanges, stampModSettings, syncClientCoreConfig } =
  await import(`${OUT}clientConfigService.js`);

const settings = (extra = {}) => ({
  enabledMods: ['FPS Counter', 'ToggleSprint/Sneak'],
  fpsSettings: {
    position: 'Top Left', color: '#FFFFFF', textColorToggle: true, background: '#000000',
    backgroundToggle: true, opacity: 50, fontSize: 14, showAverage: true,
  },
  ...extra,
});

async function instance(launcherSettings, inGame) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'gravity-ingame-'));
  test.after(() => fs.rmSync(dir, { recursive: true, force: true }));
  const file = await syncClientCoreConfig(dir, launcherSettings);
  const config = JSON.parse(fs.readFileSync(file, 'utf8'));
  if (inGame) fs.writeFileSync(file, JSON.stringify(inGame(config)));
  return { dir, read: () => JSON.parse(fs.readFileSync(file, 'utf8')) };
}

test('takes over a change made in-game, and keeps it on the next sync', async () => {
  const game = await instance(settings(), (c) => ({
    ...c,
    enabledMods: ['ToggleSprint/Sneak', 'Keystrokes'],
    hudPositions: { Keystrokes: { x: 0.5, y: 1 } },
    fps: { ...c.fps, textColor: '#55FF55', fontSize: 18 },
    moduleOptions: { toggleSprint: true, toggleSneak: true, zoomFactor: 6 },
    changedInGameAt: 2000,
  }));

  const updated = applyInGameChanges(settings({ modSettingsChangedAt: 1000 }), [game.dir]);
  assert.deepEqual(updated.enabledMods, ['ToggleSprint/Sneak', 'Keystrokes']);
  assert.equal(updated.fpsSettings.color, '#55FF55');
  assert.equal(updated.fpsSettings.position, 'Top Left');

  await syncClientCoreConfig(game.dir, updated);
  const written = game.read();
  assert.deepEqual(written.enabledMods, ['ToggleSprint/Sneak', 'Keystrokes']);
  assert.deepEqual(written.hudPositions, { Keystrokes: { x: 0.5, y: 1 } });
  assert.equal(written.fps.fontSize, 18);
  assert.equal(written.changedInGameAt, undefined);
  assert.equal(written.moduleOptions.zoomFactor, 6);
});

test('a newer change in the launcher wins over an older one in-game', async () => {
  const game = await instance(settings(), (c) => ({ ...c, enabledMods: [], changedInGameAt: 1000 }));
  assert.equal(applyInGameChanges(settings({ modSettingsChangedAt: 2000 }), [game.dir]), null);
});

test('takes the newest of several instances and ignores ones without changes', async () => {
  const untouched = await instance(settings());
  const older = await instance(settings(), (c) => ({ ...c, enabledMods: ['Keystrokes'], changedInGameAt: 10 }));
  const newer = await instance(settings(), (c) => ({ ...c, enabledMods: ['Armor Status'], changedInGameAt: 20 }));
  const updated = applyInGameChanges(settings(), [newer.dir, untouched.dir, older.dir, '/nonexistent']);
  assert.deepEqual(updated.enabledMods, ['Armor Status']);
});

test('saving from the launcher keeps dragged positions and dates only mod changes', () => {
  const current = settings({
    modSettingsChangedAt: 5,
    hudPositions: { 'FPS Counter': { x: 1, y: 1 }, Keystrokes: { x: 0, y: 0 } },
  });

  const unrelated = stampModSettings(current, settings({ ram: '8G' }), 99);
  assert.equal(unrelated.modSettingsChangedAt, 5);
  assert.deepEqual(unrelated.hudPositions, current.hudPositions);

  const moved = settings();
  moved.fpsSettings.position = 'Bottom Right';
  const stamped = stampModSettings(current, moved, 99);
  assert.equal(stamped.modSettingsChangedAt, 99);
  assert.deepEqual(Object.keys(stamped.hudPositions), ['Keystrokes']);
});

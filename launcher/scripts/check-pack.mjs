/**
 * Checks that the mod pack can actually be installed: every mod and the
 * libraries it depends on have a build for the pack's Minecraft version, and
 * the companion mod targets that same version. Run after `npm run build:main`.
 */
import * as fs from 'node:fs';
import { planInstall } from '../out/main/services/modPlan.js';
import { ModrinthService } from '../out/main/services/modrinthService.js';
import { satisfiesRange } from '../out/main/services/versionRange.js';

const read = (path) => fs.readFileSync(new URL(path, import.meta.url), 'utf8');
const pack = JSON.parse(read('../../packs/standard/pack.json'));
const mod = JSON.parse(read('../../client-core/src/main/resources/fabric.mod.json'));
const version = pack.minecraftVersion;
const failures = [];

if (!satisfiesRange(version, mod.depends.minecraft)) {
  failures.push(`The companion mod needs Minecraft ${mod.depends.minecraft}, but the pack is ${version}.`);
}

const wanted = (mods, required) =>
  mods.map((m) => ({ id: m.id, name: m.name, projectId: m.modrinth.projectId, required }));
const list = [
  ...wanted(pack.requiredMods, true),
  ...wanted(Object.values(pack.optionalGroups).flatMap((g) => g.mods), false),
];

try {
  const plan = await planInstall(list, (id) => ModrinthService.resolveMod(id, version));
  console.log(`${plan.mods.length} files resolve for Minecraft ${version}.`);
  // An optional mod that lags behind a release is expected, so it only warns.
  for (const skipped of plan.skipped) console.log(`::warning::${skipped.name}: ${skipped.reason}`);
} catch (err) {
  failures.push(err.message);
}

for (const failure of failures) console.log(`::error::${failure}`);
process.exit(failures.length ? 1 : 0);

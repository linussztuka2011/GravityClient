import { NoCompatibleBuildError, type ResolvedMod } from './modrinthService.js';

/**
 * Turns the list of mods the player asked for into the list of files to
 * download, following each mod's required dependencies.
 *
 * Fabric refuses to start the game over a single missing library, so a mod is
 * only worth installing if everything it needs can be installed with it.
 */

export interface WantedMod {
  id: string;
  name: string;
  projectId: string;
  /** A required mod that cannot be installed fails the whole plan. */
  required: boolean;
}

export interface PlannedMod {
  id: string;
  name: string;
  build: ResolvedMod;
}

export interface InstallPlan {
  mods: PlannedMod[];
  skipped: Array<{ name: string; reason: string }>;
}

export async function planInstall(
  wanted: WantedMod[],
  resolve: (projectId: string) => Promise<ResolvedMod>
): Promise<InstallPlan> {
  const builds = new Map<string, Promise<ResolvedMod>>();
  const lookup = (projectId: string) => {
    if (!builds.has(projectId)) builds.set(projectId, resolve(projectId));
    return builds.get(projectId)!;
  };

  const planned = new Map<string, PlannedMod>();
  const skipped: InstallPlan['skipped'] = [];

  for (const mod of wanted) {
    // Collected per mod, so a mod that turns out to be unusable leaves none of
    // its libraries behind.
    const additions = new Map<string, PlannedMod>();
    const visit = async (projectId: string, id: string, name: string, isDependency = false): Promise<void> => {
      if (planned.has(projectId) || additions.has(projectId)) return;
      let build: ResolvedMod;
      try {
        build = await lookup(projectId);
      } catch (err) {
        // Modrinth metadata sometimes marks another loader's library as
        // required by a Fabric build. A project that has never had a Fabric
        // build cannot be something Fabric needs.
        if (isDependency && err instanceof NoCompatibleBuildError && !err.hasFabricBuild) return;
        throw err;
      }
      additions.set(projectId, { id, name, build });
      for (const dependency of build.requiredProjects) {
        const listed = wanted.find((w) => w.projectId === dependency);
        await visit(
          dependency,
          listed?.id ?? dependency,
          listed?.name ?? `a library needed by ${mod.name}`,
          true
        );
      }
    };

    try {
      await visit(mod.projectId, mod.id, mod.name);
    } catch (err) {
      if (err instanceof NoCompatibleBuildError && !mod.required) {
        skipped.push({ name: mod.name, reason: err.message });
        continue;
      }
      throw err;
    }
    additions.forEach((value, key) => planned.set(key, value));
  }

  return { mods: [...planned.values()], skipped };
}

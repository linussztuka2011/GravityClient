import { applyInGameChanges } from './clientConfigService.js';
import { InstanceService } from './instanceService.js';
import { MinecraftPaths } from './minecraftPaths.js';
import { SettingsService } from './settingsService.js';

let listener: (() => void) | null = null;

/** Lets the window know it should reload its settings. */
export function onInGameChanges(callback: () => void): void {
  listener = callback;
}

/** Copies anything the player changed in the in-game menu into the launcher. */
export function pullInGameChanges(): void {
  try {
    const dirs = InstanceService.getInstances().map((i) => MinecraftPaths.getInstanceDir(i.id));
    const updated = applyInGameChanges(SettingsService.getSettings(), dirs);
    if (!updated) return;
    SettingsService.saveSettings(updated);
    listener?.();
  } catch (err: any) {
    // Never worth failing a launch over.
    console.warn(`Could not read in-game settings changes: ${err.message}`);
  }
}

/**
 * The JVM flags a version profile declares for itself.
 *
 * minecraft-launcher-core assembles its own JVM line and never reads
 * `arguments.jvm`, so flags the game relies on, such as native access for
 * Java 25, would silently be missing.
 */

interface OsRule {
  action: 'allow' | 'disallow';
  os?: { name?: string; arch?: string };
  features?: Record<string, boolean>;
}

const OS_NAMES: Record<string, string> = { darwin: 'osx', win32: 'windows', linux: 'linux' };

function allowed(rules: OsRule[] | undefined, platform: string, arch: string): boolean {
  if (!rules) return true;
  let result = false;
  for (const rule of rules) {
    // Feature flags (demo mode, custom resolution) are never switched on here.
    if (rule.features) continue;
    const nameMatches = !rule.os?.name || rule.os.name === OS_NAMES[platform];
    const archMatches = !rule.os?.arch || (rule.os.arch === 'x86' ? arch === 'ia32' : rule.os.arch === arch);
    if (nameMatches && archMatches) result = rule.action === 'allow';
  }
  return result;
}

/**
 * Flags to hand to the JVM. Entries with `${...}` placeholders and the
 * classpath are left out: minecraft-launcher-core supplies those itself.
 */
export function profileJvmArguments(profile: any, platform: string, arch: string): string[] {
  const result: string[] = [];
  for (const entry of profile?.arguments?.jvm ?? []) {
    const values: string[] =
      typeof entry === 'string'
        ? [entry]
        : allowed(entry.rules, platform, arch)
          ? [entry.value].flat()
          : [];
    for (const value of values) {
      if (value === '-cp' || value.includes('${')) continue;
      // Fabric's own profile pads this flag with spaces.
      result.push(value.trim());
    }
  }
  return [...new Set(result)];
}

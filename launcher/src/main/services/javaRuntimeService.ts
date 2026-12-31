import * as fs from 'fs';
import * as path from 'path';
import { execFile } from 'child_process';
import { downloadFile, verifyHash, DEFAULT_USER_AGENT } from './download.js';

/**
 * Supplies the Java runtime a Minecraft version asks for.
 *
 * Minecraft 26.x needs Java 25, which most machines do not have. Rather than
 * send the player off to install a JDK, this fetches Mojang's own runtime, the
 * same files the official launcher uses, verified file by file against the
 * SHA-1s in Mojang's manifest.
 */

const RUNTIME_INDEX_URL =
  'https://launchermeta.mojang.com/v1/products/java-runtime/2ec0cc96c44e5a76b9c8b7c39df7210883d12871/all.json';
const COMPLETE_MARKER = '.complete';
const PARALLEL_DOWNLOADS = 8;

type Log = (message: string, level: 'info' | 'warn' | 'error') => void;

export interface RuntimeRequest {
  /** From the version profile, e.g. "java-runtime-epsilon". */
  component: string;
  majorVersion: number;
  /** Directory the managed runtimes live in. */
  runtimeRoot: string;
  /** The player's own Java from Settings, used only when new enough. */
  customJava?: string;
  log?: Log;
  onProgress?: (percent: number) => void;
}

/** Mojang's name for this machine, or null when it publishes no runtime for it. */
export function runtimePlatform(platform: NodeJS.Platform, arch: string): string | null {
  if (platform === 'darwin') return arch === 'arm64' ? 'mac-os-arm64' : 'mac-os';
  if (platform === 'win32') return arch === 'arm64' ? 'windows-arm64' : 'windows-x64';
  if (platform === 'linux' && arch === 'x64') return 'linux';
  return null;
}

export function javaExecutable(runtimeDir: string, platform: NodeJS.Platform): string {
  if (platform === 'darwin') {
    return path.join(runtimeDir, 'jre.bundle', 'Contents', 'Home', 'bin', 'java');
  }
  return path.join(runtimeDir, 'bin', platform === 'win32' ? 'javaw.exe' : 'java');
}

/** Major version of a `java -version` report, or null if unrecognised. */
export function parseJavaMajor(versionOutput: string): number | null {
  const match = /version "(\d+)(?:\.(\d+))?/.exec(versionOutput);
  if (!match) return null;
  // Java 8 and earlier report themselves as 1.x.
  return match[1] === '1' && match[2] ? Number(match[2]) : Number(match[1]);
}

export function probeJava(javaPath: string): Promise<number | null> {
  return new Promise((resolve) => {
    execFile(javaPath, ['-version'], (error, stdout, stderr) => {
      resolve(error ? null : parseJavaMajor(`${stderr}\n${stdout}`));
    });
  });
}

/** Resolves a manifest path inside `root`, refusing anything that escapes it. */
function inside(root: string, relative: string): string {
  const resolved = path.resolve(root, relative);
  if (!resolved.startsWith(path.resolve(root) + path.sep)) {
    throw new Error(`Runtime manifest entry escapes the runtime folder: ${relative}`);
  }
  return resolved;
}

async function fetchJson<T>(url: string): Promise<T> {
  const response = await fetch(url, { headers: { 'User-Agent': DEFAULT_USER_AGENT } });
  if (!response.ok) throw new Error(`HTTP ${response.status} from ${url}`);
  return (await response.json()) as T;
}

/** Writes every directory, file and link of a runtime manifest into `targetDir`. */
export async function installRuntimeFiles(
  files: Record<string, any>,
  targetDir: string,
  onProgress?: (percent: number) => void
): Promise<void> {
  fs.mkdirSync(targetDir, { recursive: true });
  const entries = Object.entries(files);

  for (const [name, entry] of entries) {
    if (entry.type === 'directory') fs.mkdirSync(inside(targetDir, name), { recursive: true });
  }

  const queue = entries.filter(([, entry]) => entry.type === 'file');
  const total = queue.length;
  let done = 0;
  const worker = async () => {
    for (let next = queue.shift(); next; next = queue.shift()) {
      const [name, entry] = next;
      const destination = inside(targetDir, name);
      const { url, sha1, size } = entry.downloads.raw;
      fs.mkdirSync(path.dirname(destination), { recursive: true });
      // Files that already match are kept, so an interrupted install resumes.
      if (!verifyHash(destination, sha1)) {
        await downloadFile(url, destination, { sha1, expectedBytes: size });
      }
      if (entry.executable) fs.chmodSync(destination, 0o755);
      onProgress?.(Math.round((++done / total) * 100));
    }
  };
  await Promise.all(Array.from({ length: PARALLEL_DOWNLOADS }, worker));

  for (const [name, entry] of entries) {
    if (entry.type !== 'link') continue;
    const link = inside(targetDir, name);
    inside(targetDir, path.join(path.dirname(name), entry.target));
    fs.mkdirSync(path.dirname(link), { recursive: true });
    fs.rmSync(link, { force: true });
    fs.symlinkSync(entry.target, link);
  }
}

/** Returns the path of a `java` new enough to run the requested version. */
export async function ensureJavaRuntime(request: RuntimeRequest): Promise<string> {
  const { component, majorVersion, runtimeRoot, onProgress } = request;
  const log: Log = request.log ?? (() => {});

  const custom = request.customJava?.trim();
  if (custom) {
    const major = await probeJava(custom);
    if (major !== null && major >= majorVersion) {
      log(`Using your Java ${major} at ${custom}`, 'info');
      return custom;
    }
    log(
      major === null
        ? `Custom Java path does not work: ${custom}. Using Mojang's runtime instead.`
        : `Custom Java is version ${major}, but this Minecraft needs ${majorVersion}. Using Mojang's runtime instead.`,
      'warn'
    );
  }

  const platform = runtimePlatform(process.platform, process.arch);
  if (!platform) {
    throw new Error(
      `Mojang ships no Java runtime for ${process.platform}/${process.arch}. ` +
      `Install Java ${majorVersion} and set its path in Settings.`
    );
  }

  const targetDir = path.join(runtimeRoot, component, platform);
  const marker = path.join(targetDir, COMPLETE_MARKER);
  const executable = javaExecutable(targetDir, process.platform);
  const installed = fs.existsSync(marker) && fs.existsSync(executable)
    ? fs.readFileSync(marker, 'utf8').trim()
    : null;

  let release: any;
  try {
    const index = await fetchJson<any>(RUNTIME_INDEX_URL);
    release = index[platform]?.[component]?.[0];
    if (!release) throw new Error(`Mojang lists no "${component}" runtime for ${platform}.`);
  } catch (err: any) {
    // Offline launches keep working once a runtime is in place.
    if (installed) return executable;
    throw new Error(`Could not get Java ${majorVersion}: ${err.message}`);
  }

  if (installed === release.version.name) return executable;

  log(`Downloading Java ${release.version.name} from Mojang (first launch only)...`, 'info');
  const manifest = await fetchJson<{ files: Record<string, any> }>(release.manifest.url);
  fs.rmSync(marker, { force: true });
  await installRuntimeFiles(manifest.files, targetDir, onProgress);
  fs.writeFileSync(marker, release.version.name, 'utf8');
  log(`Java ${release.version.name} is ready.`, 'info');
  return executable;
}

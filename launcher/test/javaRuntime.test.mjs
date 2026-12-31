import test from 'node:test';
import assert from 'node:assert/strict';
import * as crypto from 'node:crypto';
import * as fs from 'node:fs';
import * as http from 'node:http';
import * as os from 'node:os';
import * as path from 'node:path';

const OUT = new URL('../out/main/services/', import.meta.url).href;
const { parseJavaMajor, runtimePlatform, installRuntimeFiles } = await import(`${OUT}javaRuntimeService.js`);
const { profileJvmArguments } = await import(`${OUT}jvmArguments.js`);

function tempDir() {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'gravity-java-'));
  test.after(() => fs.rmSync(dir, { recursive: true, force: true }));
  return dir;
}

test('reads the major version from old and new java -version output', () => {
  assert.equal(parseJavaMajor('openjdk version "25.0.5" 2026-10-20'), 25);
  assert.equal(parseJavaMajor('java version "1.8.0_412"'), 8);
  assert.equal(parseJavaMajor('openjdk version "21" 2023-09-19'), 21);
  assert.equal(parseJavaMajor('command not found'), null);
});

test('names platforms the way Mojang does', () => {
  assert.equal(runtimePlatform('darwin', 'arm64'), 'mac-os-arm64');
  assert.equal(runtimePlatform('darwin', 'x64'), 'mac-os');
  assert.equal(runtimePlatform('win32', 'x64'), 'windows-x64');
  assert.equal(runtimePlatform('linux', 'arm64'), null);
});

test('installs files and links, verifying each file', async () => {
  const body = 'binary';
  const sha1 = crypto.createHash('sha1').update(body).digest('hex');
  const server = http.createServer((_req, res) => res.end(body));
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  test.after(() => server.close());
  const raw = { url: `http://127.0.0.1:${server.address().port}/java`, sha1, size: body.length };

  const target = tempDir();
  await installRuntimeFiles(
    {
      bin: { type: 'directory' },
      'bin/java': { type: 'file', executable: true, downloads: { raw } },
      'bin/alias': { type: 'link', target: 'java' },
    },
    target
  );
  assert.equal(fs.readFileSync(path.join(target, 'bin/alias'), 'utf8'), body);
  if (process.platform !== 'win32') {
    assert.equal(fs.statSync(path.join(target, 'bin/java')).mode & 0o111, 0o111);
  }
});

test('refuses manifest entries that escape the runtime folder', async () => {
  const target = tempDir();
  await assert.rejects(() => installRuntimeFiles({ '../evil': { type: 'directory' } }, target), /escapes/);
  await assert.rejects(
    () => installRuntimeFiles({ link: { type: 'link', target: '../../etc/passwd' } }, target),
    /escapes/
  );
});

test('keeps the profile JVM flags that apply here and drops placeholders', () => {
  const profile = {
    arguments: {
      jvm: [
        { rules: [{ action: 'allow', os: { name: 'osx' } }], value: ['-XstartOnFirstThread'] },
        { rules: [{ action: 'allow', os: { arch: 'x86' } }], value: '-Xss1M' },
        '--enable-native-access=ALL-UNNAMED',
        '-Djava.library.path=${natives_directory}',
        '-cp',
        '${classpath}',
        '-DFabricMcEmu= net.minecraft.client.main.Main ',
      ],
    },
  };
  assert.deepEqual(profileJvmArguments(profile, 'darwin', 'arm64'), [
    '-XstartOnFirstThread',
    '--enable-native-access=ALL-UNNAMED',
    '-DFabricMcEmu= net.minecraft.client.main.Main',
  ]);
  assert.ok(!profileJvmArguments(profile, 'linux', 'x64').includes('-XstartOnFirstThread'));
});

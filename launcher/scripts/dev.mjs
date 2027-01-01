// Opens the launcher in development: starts the page server, then Electron.
import { spawn } from 'node:child_process';
import electron from 'electron';
import { createServer } from 'vite';

let server;
try {
  server = await createServer();
  await server.listen();
} catch (error) {
  // `npm run dev` is already serving the page in another terminal: use that one.
  if (!String(error?.message).includes('already in use')) throw error;
  await server?.close();
  server = undefined;
}

const app = spawn(electron, ['.', '--no-sandbox', ...process.argv.slice(2)], { stdio: 'inherit' });

app.on('exit', async (code) => {
  await server?.close();
  process.exit(code ?? 1);
});

for (const signal of ['SIGINT', 'SIGTERM']) {
  process.on(signal, () => app.kill(signal));
}

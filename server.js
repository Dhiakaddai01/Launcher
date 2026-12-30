import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const HOST = '0.0.0.0';
const APP_PORT = 3000;

const ALLOWED_DOCS = [
  'README.md',
  '.github/workflows/build-apk.yml',
  'gradle.properties',
  'app/build.gradle.kts',
  'docs/FEATURE_TRACEABILITY.md',
  'docs/ARCHITECTURE.md',
  'docs/TESTING.md',
  'docs/ANDROID_COMPATIBILITY.md'
];
const ALLOWED_DOC_SET = new Set(ALLOWED_DOCS);

function countFilesRecursive(dir, predicate) {
  let count = 0;
  if (!fs.existsSync(dir)) return 0;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (entry.name === 'node_modules' || entry.name === 'build' || entry.name === '.gradle') continue;
      count += countFilesRecursive(full, predicate);
    } else if (predicate(full)) {
      count += 1;
    }
  }
  return count;
}

function readGradleProps() {
  const propsPath = path.join(__dirname, 'gradle.properties');
  const result = { versionName: '1.0.0', versionCode: '1' };
  if (!fs.existsSync(propsPath)) return result;
  const text = fs.readFileSync(propsPath, 'utf8');
  for (const line of text.split(/\r?\n/)) {
    const trimmed = line.trim();
    if (trimmed.startsWith('APP_VERSION_NAME=')) {
      result.versionName = trimmed.slice('APP_VERSION_NAME='.length).trim() || result.versionName;
    } else if (trimmed.startsWith('APP_VERSION_CODE=')) {
      result.versionCode = trimmed.slice('APP_VERSION_CODE='.length).trim() || result.versionCode;
    }
  }
  return result;
}

function sendJson(res, statusCode, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store'
  });
  res.end(body);
}

const server = http.createServer((req, res) => {
  const reqUrl = new URL(req.url || '/', `http://localhost:${APP_PORT}`);
  const pathname = reqUrl.pathname;

  if (req.method === 'GET' && pathname === '/health') {
    return sendJson(res, 200, { status: 'ok' });
  }

  if (req.method === 'GET' && pathname === '/api/info') {
    const props = readGradleProps();
    const kotlinMainFiles = countFilesRecursive(
      path.join(__dirname, 'app', 'src', 'main'),
      (f) => f.endsWith('.kt')
    );
    const kotlinTestFiles = countFilesRecursive(
      path.join(__dirname, 'app', 'src', 'test'),
      (f) => f.endsWith('.kt')
    );
    const xmlResources = countFilesRecursive(
      path.join(__dirname, 'app', 'src', 'main', 'res'),
      (f) => f.endsWith('.xml')
    );
    const docsPresent = ALLOWED_DOCS.filter((rel) =>
      fs.existsSync(path.join(__dirname, rel))
    );

    return sendJson(res, 200, {
      name: 'Vela Launcher',
      packageName: 'com.vela.launcher',
      versionName: props.versionName,
      versionCode: props.versionCode,
      minSdk: 26,
      targetSdk: 35,
      workflowPath: '.github/workflows/build-apk.yml',
      stats: {
        kotlinMainFiles,
        kotlinTestFiles,
        xmlResources
      },
      docs: docsPresent
    });
  }

  if (req.method === 'GET' && pathname === '/api/doc') {
    const docPath = reqUrl.searchParams.get('path') || '';
    if (!ALLOWED_DOC_SET.has(docPath)) {
      return sendJson(res, 404, { error: 'Document not allowed or not found' });
    }
    const fullPath = path.resolve(__dirname, docPath);
    if (!fullPath.startsWith(__dirname + path.sep) || !fs.existsSync(fullPath)) {
      return sendJson(res, 404, { error: 'File not found' });
    }
    const content = fs.readFileSync(fullPath, 'utf8');
    return sendJson(res, 200, { path: docPath, content });
  }

  if (req.method === 'GET' && (pathname === '/' || pathname === '/index.html')) {
    const htmlPath = path.join(__dirname, 'preview', 'index.html');
    if (!fs.existsSync(htmlPath)) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      return res.end('Preview page not found');
    }
    const html = fs.readFileSync(htmlPath, 'utf8');
    res.writeHead(200, {
      'Content-Type': 'text/html; charset=utf-8',
      'Cache-Control': 'no-store'
    });
    return res.end(html);
  }

  res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
  res.end('Not found');
});

server.listen(APP_PORT, HOST, () => {
  console.log(`Vela Launcher preview server listening on http://${HOST}:${APP_PORT}`);
});

function shutdown() {
  server.close(() => process.exit(0));
  setTimeout(() => process.exit(0), 2000).unref();
}

process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);

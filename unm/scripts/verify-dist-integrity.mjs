import { existsSync, readFileSync, readdirSync, statSync } from 'node:fs'
import { join, relative, resolve } from 'node:path'
import console from 'node:console'

const dist = resolve('dist')
const fail = (reason) => {
  throw new Error(`dist integrity: ${reason}`)
}
const required = (path) => {
  if (!existsSync(join(dist, path))) fail(`missing ${path}`)
}
required('index.html')
required('.vite/manifest.json')
required('qsp-build-info.json')
const publicBuildInfo = JSON.parse(
  readFileSync(join(dist, 'qsp-build-info.json'), 'utf8'),
)
const publicKeys = Object.keys(publicBuildInfo).sort()
if (
  JSON.stringify(publicKeys) !==
  JSON.stringify(['buildIdentityHash', 'frontendBuildId', 'sourceRevision'])
)
  fail('public build info has unexpected fields')
const manifest = JSON.parse(
  readFileSync(join(dist, '.vite/manifest.json'), 'utf8'),
)
if (Object.keys(manifest).length === 0) fail('empty manifest')
const hashed = /-[a-zA-Z0-9_-]{8,}\.(js|css)$/
const checkAsset = (path) => {
  if (typeof path !== 'string' || path.startsWith('/') || path.includes('..'))
    fail(`unsafe asset path ${path}`)
  required(path)
  if (/\.(js|css)$/.test(path) && !hashed.test(path))
    fail(`unhashed JS/CSS asset ${path}`)
}
for (const entry of Object.values(manifest)) {
  if (entry.file) checkAsset(entry.file)
  for (const css of entry.css ?? []) checkAsset(css)
  for (const asset of entry.assets ?? []) checkAsset(asset)
  for (const reference of [
    ...(entry.imports ?? []),
    ...(entry.dynamicImports ?? []),
  ]) {
    if (!(reference in manifest)) fail(`missing manifest entry ${reference}`)
  }
}
const walk = (dir) => {
  for (const name of readdirSync(dir)) {
    const path = join(dir, name)
    if (statSync(path).isDirectory()) {
      walk(path)
      continue
    }
    const rel = relative(dist, path)
    if (/\.(js|css)$/.test(rel) && !hashed.test(rel))
      fail(`unhashed JS/CSS asset ${rel}`)
    if (/\.map$|(^|\/)(sw\.js|service-worker\.js|workbox[^/]*)$/i.test(rel))
      fail(`forbidden output ${rel}`)
    if (/(^|\/)(__fixtures__|fixtures|test-results|\.env)(\/|$)/i.test(rel))
      fail(`test or secret fixture ${rel}`)
    if (/\.(js|html)$/.test(rel)) {
      const content = readFileSync(path, 'utf8')
      if (/serviceWorker\s*\.\s*register\s*\(/.test(content))
        fail(`Service Worker registration in ${rel}`)
      if (
        /-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----|AKIA[0-9A-Z]{16}/.test(
          content,
        )
      )
        fail(`obvious credential material in ${rel}`)
    }
  }
}
walk(dist)
const index = readFileSync(join(dist, 'index.html'), 'utf8')
if (/<script[^>]+src=["']https?:\/\//i.test(index))
  fail('remote runtime script')
if (/serviceWorker\s*\.\s*register\s*\(/.test(index))
  fail('Service Worker registration')
console.log('dist integrity PASS')

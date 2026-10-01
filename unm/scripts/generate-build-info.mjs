import { createHash } from 'node:crypto'
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs'
import process from 'node:process'
import { identityHash } from './build-identity.mjs'

const sourceRevision = process.env.QSP_SOURCE_REVISION ?? 'UNKNOWN'
const sourceTreeState = process.env.QSP_SOURCE_TREE_STATE ?? 'UNKNOWN'
if (!/^(UNKNOWN|[0-9a-f]{40})$/.test(sourceRevision))
  throw new Error('Invalid source revision')
if (!['CLEAN', 'DIRTY', 'UNKNOWN'].includes(sourceTreeState))
  throw new Error('Invalid source tree state')

const lockBytes = readFileSync('package-lock.json')
const lockfileHash = createHash('sha256').update(lockBytes).digest('hex')
const pkg = JSON.parse(readFileSync('package.json', 'utf8'))
const lock = JSON.parse(lockBytes.toString('utf8'))
const nodeVersion = process.version
const packageManager = process.env.QSP_PACKAGE_MANAGER ?? 'UNKNOWN'
const viteVersion = lock.packages['node_modules/vite'].version
const applicationVersion = pkg.version
const buildIdentityHash = identityHash([
  'frontend-v1',
  sourceRevision,
  sourceTreeState,
  nodeVersion,
  packageManager,
  lockfileHash,
  viteVersion,
  applicationVersion,
])
const info = {
  frontendBuildId: buildIdentityHash,
  sourceRevision,
  sourceTreeState,
  nodeVersion,
  packageManager,
  lockfileHash,
  viteVersion,
  applicationVersion,
  builtAt: new Date().toISOString(),
  buildIdentityHash,
}
mkdirSync('target', { recursive: true })
writeFileSync(
  'target/qsp-build-info.json',
  `${JSON.stringify(info, null, 2)}\n`,
)
writeFileSync(
  'dist/qsp-build-info.json',
  `${JSON.stringify({ frontendBuildId: info.frontendBuildId, sourceRevision: info.sourceRevision, buildIdentityHash: info.buildIdentityHash }, null, 2)}\n`,
)

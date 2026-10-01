import assert from 'node:assert/strict'
import { test } from 'node:test'
import { identityHash } from './build-identity.mjs'

test('stable fields produce stable identity; revision and lock changes do not', () => {
  const fields = [
    'frontend-v1',
    'revision-a',
    'CLEAN',
    'v24',
    'npm@11',
    'lock-a',
    'vite-8',
    'app-1',
  ]
  assert.equal(identityHash(fields), identityHash([...fields]))
  assert.notEqual(
    identityHash(fields),
    identityHash(fields.with(1, 'revision-b')),
  )
  assert.notEqual(identityHash(fields), identityHash(fields.with(5, 'lock-b')))
  // builtAt is not in fields, so changing the observation time has no effect.
})

import { createHash } from 'node:crypto'

// Ordered NUL-delimited UTF-8 fields are the canonical deterministic input.
// builtAt is observation metadata and never enters this hash.
export function identityHash(fields) {
  const hash = createHash('sha256')
  for (const field of fields) hash.update(String(field)).update('\0')
  return hash.digest('hex')
}

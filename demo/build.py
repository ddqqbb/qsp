#!/usr/bin/env python3
"""Build the standalone QSP HTML from an ordered list of byte-exact fragments.

This is an intentionally dependency-free concatenation, not an ES-module bundler.
Some JavaScript fragments rely on shared lexical scope or previous fragments.
"""
import argparse
import hashlib
import json
from pathlib import Path, PurePosixPath
import sys
import tempfile
import os
import re

ROOT = Path(__file__).resolve().parent


def fail(message):
    raise ValueError(message)


def git_blob(data):
    return hashlib.sha1(f"blob {len(data)}\0".encode("ascii") + data).hexdigest()


def source_path(value, suffix):
    if not isinstance(value, str) or not value or "\\" in value:
        fail(f"Invalid source path: {value!r}")
    p = PurePosixPath(value)
    if p.is_absolute() or ".." in p.parts or p.as_posix() != value or p.suffix != suffix:
        fail(f"Invalid source path: {value!r}")
    if not p.parts or p.parts[0] not in {"src", "mock"}:
        fail(f"Source must be in src/ or mock/: {value}")
    candidate = ROOT / value
    if any(part.is_symlink() for part in (candidate, *candidate.parents) if part != ROOT and part.is_relative_to(ROOT)):
        fail(f"Symbolic links are not allowed in source paths: {value}")
    path = candidate.resolve()
    if not path.is_relative_to(ROOT) or not path.is_file():
        fail(f"Missing source or path outside demo/: {value}")
    return path


def read_source(path):
    data = path.read_bytes()
    data.decode("utf-8")
    if not data or b"\r" in data or data.startswith(b"\xef\xbb\xbf"):
        fail(f"Expected nonempty UTF-8/LF without BOM: {path.relative_to(ROOT)}")
    return data


def source_inventory():
    """All runtime source files must be explicitly listed; docs/tests stay outside."""
    files = set()
    for folder in ("src", "mock"):
        root = ROOT / folder
        if not root.is_dir() or root.is_symlink():
            fail(f"Missing or symbolic source directory: {folder}")
        for path in root.rglob("*"):
            if path.is_symlink():
                fail(f"Unexpected symbolic link: {path.relative_to(ROOT)}")
            if path.is_file() and path.suffix.lower() in {".html", ".js", ".css"}:
                files.add(path.resolve())
    return files


def unique_keys(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            fail(f"Duplicate JSON key in manifest: {key}")
        result[key] = value
    return result


def build():
    manifest = json.loads((ROOT / "manifest.json").read_text(encoding="utf-8"), object_pairs_hook=unique_keys)
    if manifest.get("schema") != 1 or manifest.get("output") != "index.html":
        fail("Unsupported manifest schema or output")
    template = source_path(manifest["template"], ".html")
    shell = read_source(template)
    if b"<style>@@QSP_CSS@@</style>" not in shell or b"<script>@@QSP_JS@@</script>" not in shell:
        fail("Template tokens must be in their original inline tags")
    seen = {template}
    groups = {}
    for key, suffix, token in [("css", ".css", b"@@QSP_CSS@@"), ("javascript", ".js", b"@@QSP_JS@@")]:
        paths = manifest[key]
        if not isinstance(paths, list) or not paths:
            fail(f"Empty or invalid ordered list: {key}")
        blocks = []
        for name in paths:
            path = source_path(name, suffix)
            if path in seen:
                fail(f"Duplicate fragment: {name}")
            seen.add(path)
            data = read_source(path)  # Never normalize bytes or newlines.
            if b"@@QSP_CSS@@" in data or b"@@QSP_JS@@" in data:
                fail(f"Reserved template token in source: {name}")
            blocks.append(data)
        if shell.count(token) != 1:
            fail(f"Expected exactly one {token.decode()} token in shell")
        groups[token] = b"".join(blocks)
    unlisted = source_inventory() - seen
    if unlisted:
        fail("Runtime source files missing from manifest: " + ", ".join(str(p.relative_to(ROOT)) for p in sorted(unlisted)))
    # Keep the original classic, inline script scope and exact CSS cascade order.
    data = shell.replace(b"@@QSP_CSS@@", groups[b"@@QSP_CSS@@"], 1).replace(b"@@QSP_JS@@", groups[b"@@QSP_JS@@"], 1)
    data.decode("utf-8")
    for tag in (b"<style>", b"</style>", b"<script>", b"</script>"):
        if data.count(tag) != 1:
            fail(f"Expected exactly one inline {tag.decode()} in generated HTML")
    # The product is still a single offline classic script and stylesheet.
    if len(re.findall(rb"<script\b", data, re.I)) != 1 or len(re.findall(rb"</script\s*>", data, re.I)) != 1:
        fail("Unexpected additional or noncanonical script tag")
    if len(re.findall(rb"<style\b", data, re.I)) != 1 or len(re.findall(rb"</style\s*>", data, re.I)) != 1:
        fail("Unexpected additional or noncanonical style tag")
    if re.search(rb"<link\b[^>]*\bhref\s*=", shell, re.I) or b"connect-src 'none'" not in shell:
        fail("Offline shell contract changed; review the network boundary explicitly")
    return manifest, data


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Check existing index.html without writing")
    parser.add_argument("--verify-baseline", action="store_true", help="Require the original migration baseline bytes and hashes (only for no-change migration)")
    args = parser.parse_args()
    manifest, data = build()
    output = ROOT / manifest["output"]
    if output.is_symlink():
        fail("index.html may not be a symbolic link")
    sha = hashlib.sha256(data).hexdigest()
    blob = git_blob(data)
    if args.verify_baseline:
        expected = manifest["baseline"]
        if (len(data), sha, blob) != (expected["bytes"], expected["sha256"], expected["git_blob"]):
            fail("Generated HTML differs from the recorded migration baseline")
    if args.check:
        if not output.is_file() or output.read_bytes() != data:
            fail("index.html is missing or stale; run python build.py")
        operation = "CHECK PASS"
    elif output.is_file() and output.read_bytes() == data:
        operation = "UNCHANGED"
    else:
        # Replace only after all assembly checks pass; do not leave a partial HTML file.
        fd, name = tempfile.mkstemp(prefix=".index-", suffix=".tmp", dir=ROOT)
        try:
            with os.fdopen(fd, "wb") as f:
                f.write(data)
            os.chmod(name, 0o644)
            os.replace(name, output)
        finally:
            if os.path.exists(name):
                os.unlink(name)
        operation = "BUILT"
    print(f"{operation}: index.html ({len(data)} bytes)\nSHA-256: {sha}\nGit blob: {blob}")


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, KeyError, TypeError) as exc:
        print(f"BUILD ERROR: {exc}", file=sys.stderr)
        sys.exit(1)

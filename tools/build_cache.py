#!/usr/bin/env python3
"""Content-addressed skip cache for the OmniPath database builders (v61 Phase 5).

The two database builds (tools/build_knowledge.py, tools/build_v11.py) used to
regenerate everything from scratch on every run, even when no input had
changed. This module fingerprints every input that can affect the output
(source tree, builder code, schema, app query source) with SHA-256 and
records the fingerprint in a small JSON manifest next to the intermediate
database. A builder may skip its work only when:

  * the recorded fingerprint matches the current inputs exactly, and
  * every declared output still exists with the exact size and SHA-256
    recorded when it was built (a truncated or tampered output misses).

Any input change, missing output, missing/corrupt manifest, or an explicit
--force rebuilds from scratch, so the cache can never ship stale data: it is
a pure optimisation, and the release verifier still runs against the result.
"""
import hashlib
import json
import os
import sys


def _hash_file(h, path):
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)


def fingerprint(paths):
    """SHA-256 over the given files/directories (paths + contents, sorted).

    Directories are walked recursively; relative paths are hashed too, so a
    rename or a new/removed file changes the fingerprint even when the bytes
    are identical. Missing paths hash as a marker, so creating the file later
    also changes the fingerprint.
    """
    h = hashlib.sha256()
    h.update(b'omnipath-build-cache-v1\0')
    h.update(sys.version.encode())
    h.update(b'\0')
    for root in paths:
        root = os.path.abspath(root)
        if os.path.isdir(root):
            entries = []
            for dirpath, dirnames, filenames in os.walk(root):
                dirnames.sort()
                for name in sorted(filenames):
                    entries.append(os.path.join(dirpath, name))
            for path in entries:
                rel = os.path.relpath(path, root)
                h.update(b'F\0' + rel.encode() + b'\0')
                _hash_file(h, path)
                h.update(b'\0')
        elif os.path.isfile(root):
            h.update(b'F\0' + os.path.basename(root).encode() + b'\0')
            _hash_file(h, root)
            h.update(b'\0')
        else:
            h.update(b'MISSING\0' + root.encode() + b'\0')
    return h.hexdigest()


def load_manifest(path):
    try:
        with open(path, encoding='utf-8') as f:
            data = json.load(f)
        return data if isinstance(data, dict) else {}
    except (OSError, ValueError):
        return {}


def _output_state(path):
    h = hashlib.sha256()
    _hash_file(h, path)
    return {'size': os.path.getsize(path), 'sha256': h.hexdigest()}


def cache_hit(manifest_path, fp, outputs, extra=None):
    """True only when the fingerprint matches and every output is intact.

    Each output must exist with the exact size and SHA-256 recorded by
    record(); a missing, truncated, or same-size-tampered output misses.
    Manifests recorded before output hashes existed also miss (rebuild).
    `extra` is an optional dict of additional recorded values (for example
    the output path) that must also match exactly.
    """
    manifest = load_manifest(manifest_path)
    if manifest.get('fingerprint') != fp:
        return False
    for key, value in (extra or {}).items():
        if manifest.get(key) != value:
            return False
    recorded = manifest.get('outputs')
    if not isinstance(recorded, dict):
        return False
    for p in outputs:
        state = recorded.get(os.path.abspath(p))
        if not isinstance(state, dict) or not os.path.isfile(p):
            return False
        if os.path.getsize(p) == 0 or _output_state(p) != state:
            return False
    return True


def record(manifest_path, fp, outputs, extra=None):
    manifest = {'fingerprint': fp,
                'outputs': {os.path.abspath(p): _output_state(p) for p in outputs}}
    manifest.update(extra or {})
    os.makedirs(os.path.dirname(os.path.abspath(manifest_path)), exist_ok=True)
    tmp = manifest_path + '.tmp'
    with open(tmp, 'w', encoding='utf-8') as f:
        json.dump(manifest, f, indent=1, sort_keys=True)
    os.replace(tmp, manifest_path)
    return manifest

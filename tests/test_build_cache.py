"""v61 Phase 5: the incremental-build skip cache must never ship stale data.

A hit requires an exact fingerprint match plus every output present; any
input change (content, rename, new file), missing output, or corrupt
manifest must miss and rebuild from scratch.
"""
import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'tools'))
import build_cache  # noqa: E402


class BuildCacheTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.src = os.path.join(self.tmp.name, 'src')
        os.makedirs(self.src)
        self.a = os.path.join(self.src, 'a.json')
        with open(self.a, 'w') as f:
            f.write('{"x": 1}')
        self.out = os.path.join(self.tmp.name, 'knowledge.db')
        with open(self.out, 'wb') as f:
            f.write(b'db')
        self.manifest = os.path.join(self.tmp.name, '.build-cache.json')

    def tearDown(self):
        self.tmp.cleanup()

    def test_hit_only_when_unchanged(self):
        fp = build_cache.fingerprint([self.src])
        self.assertFalse(build_cache.cache_hit(self.manifest, fp, [self.out]))
        build_cache.record(self.manifest, fp, [self.out])
        self.assertTrue(build_cache.cache_hit(self.manifest, fp, [self.out]))

    def test_content_change_misses(self):
        fp = build_cache.fingerprint([self.src])
        build_cache.record(self.manifest, fp, [self.out])
        with open(self.a, 'w') as f:
            f.write('{"x": 2}')
        self.assertFalse(build_cache.cache_hit(
            self.manifest, build_cache.fingerprint([self.src]), [self.out]))

    def test_new_and_renamed_files_miss(self):
        fp = build_cache.fingerprint([self.src])
        build_cache.record(self.manifest, fp, [self.out])
        with open(os.path.join(self.src, 'b.json'), 'w') as f:
            f.write('{}')
        self.assertFalse(build_cache.cache_hit(
            self.manifest, build_cache.fingerprint([self.src]), [self.out]))
        os.remove(os.path.join(self.src, 'b.json'))
        os.rename(self.a, os.path.join(self.src, 'renamed.json'))
        self.assertFalse(build_cache.cache_hit(
            self.manifest, build_cache.fingerprint([self.src]), [self.out]))

    def test_missing_output_or_manifest_misses(self):
        fp = build_cache.fingerprint([self.src])
        build_cache.record(self.manifest, fp, [self.out])
        os.remove(self.out)
        self.assertFalse(build_cache.cache_hit(self.manifest, fp, [self.out]))
        with open(self.manifest, 'w') as f:
            f.write('not json')
        with open(self.out, 'wb') as f:
            f.write(b'db')
        self.assertFalse(build_cache.cache_hit(self.manifest, fp, [self.out]))

    def test_tampered_or_truncated_output_misses(self):
        # Soi Fon QA: cache_hit must verify output size + SHA-256, not
        # mere existence — same-size tampering and truncation both miss.
        fp = build_cache.fingerprint([self.src])
        build_cache.record(self.manifest, fp, [self.out])
        with open(self.out, 'wb') as f:
            f.write(b'XX')  # same size, different bytes
        self.assertFalse(build_cache.cache_hit(self.manifest, fp, [self.out]))
        with open(self.out, 'wb') as f:
            f.write(b'd')  # truncated
        self.assertFalse(build_cache.cache_hit(self.manifest, fp, [self.out]))
        with open(self.out, 'wb') as f:
            f.write(b'db')  # restored exactly
        self.assertTrue(build_cache.cache_hit(self.manifest, fp, [self.out]))

    def test_legacy_manifest_without_output_hashes_misses(self):
        import json
        fp = build_cache.fingerprint([self.src])
        with open(self.manifest, 'w') as f:
            json.dump({'fingerprint': fp,
                       'outputs': {os.path.abspath(self.out): 2}}, f)
        self.assertFalse(build_cache.cache_hit(self.manifest, fp, [self.out]))

    def test_extra_values_must_match(self):
        fp = build_cache.fingerprint([self.src])
        build_cache.record(self.manifest, fp, [self.out], {'out': '/a/knowledge.db'})
        self.assertTrue(build_cache.cache_hit(
            self.manifest, fp, [self.out], {'out': '/a/knowledge.db'}))
        self.assertFalse(build_cache.cache_hit(
            self.manifest, fp, [self.out], {'out': '/b/knowledge.db'}))


if __name__ == '__main__':
    unittest.main()

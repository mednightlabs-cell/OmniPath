"""v61 Phase 5 guards: production signing stays separate from debug, and the
CHANGELOG keeps its backfilled v53-v60 records."""
import os
import re
import unittest

ROOT = os.path.join(os.path.dirname(__file__), '..')


def read(*parts):
    with open(os.path.join(ROOT, *parts), encoding='utf-8') as f:
        return f.read()


class SigningSeparationTest(unittest.TestCase):
    def setUp(self):
        self.gradle = read('app', 'build.gradle.kts')

    def test_debug_keystore_only_in_debug_config(self):
        self.assertEqual(self.gradle.count('debug.keystore'), 1)
        debug_block = self.gradle.split('getByName("debug")')[1].split('}')[0]
        self.assertIn('debug.keystore', debug_block)

    def test_release_signing_comes_from_out_of_band_values(self):
        for key in ('OMNIPATH_RELEASE_STORE_FILE', 'OMNIPATH_RELEASE_STORE_PASSWORD',
                    'OMNIPATH_RELEASE_KEY_ALIAS', 'OMNIPATH_RELEASE_KEY_PASSWORD'):
            self.assertIn(key, self.gradle)
        release_block = self.gradle.split('release {')[1]
        self.assertIn('signingConfigs.getByName("release")', release_block)
        self.assertNotIn('debug', release_block.split('signingConfig')[1].split('\n')[0])

    def test_partial_release_config_fails_loudly(self):
        self.assertIn('Partial release signing configuration', self.gradle)

    def test_release_secrets_are_git_ignored(self):
        gitignore = read('.gitignore')
        self.assertIn('/keystore.properties', gitignore)
        self.assertIn('*.keystore', gitignore)
        self.assertIn('!app/debug.keystore', gitignore)


class ChangelogBackfillTest(unittest.TestCase):
    def test_v53_to_v60_records_exist_in_order(self):
        changelog = read('CHANGELOG.md')
        positions = []
        for version in ('v61', 'v60', 'v59', 'v58', 'v57', 'v56', 'v55', 'v54', 'v53', 'v52'):
            match = re.search(rf'^## {version} \(', changelog, re.M)
            self.assertIsNotNone(match, f'missing CHANGELOG record for {version}')
            positions.append(match.start())
        self.assertEqual(positions, sorted(positions),
                         'CHANGELOG records must be newest-first')


if __name__ == '__main__':
    unittest.main()

import glob, json, os, unittest
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
class ExpansionManifestTests(unittest.TestCase):
    def test_step_manifests_have_profiles_and_unique_ids(self):
        profile = {}
        for line in open(os.path.join(ROOT, 'data-src/condition_profile.txt'), encoding='utf-8'):
            if line.startswith('CON:'):
                p = [x.strip() for x in line.strip().split('|')]
                profile[p[0]] = '|'.join(p[1:])
        seen = set()
        for path in sorted(glob.glob(os.path.join(ROOT, 'data-src/expansion_step*_manifest.json'))):
            m = json.load(open(path, encoding='utf-8'))
            self.assertEqual(len(m['conditions']), 165 if 'step9' in path else 160, path)
            for c in m['conditions']:
                self.assertNotIn(c['entity_id'], seen)
                seen.add(c['entity_id'])
                self.assertEqual(profile.get(c['entity_id']), c['profile'], c['entity_id'])
if __name__ == '__main__':
    unittest.main()

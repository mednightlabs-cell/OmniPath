import json, os, unittest
ROOT=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
class V44ManifestTests(unittest.TestCase):
    def test_manifest_counts_and_profiles(self):
        m=json.load(open(os.path.join(ROOT,'data-src','v44_p1_manifest.json'),encoding='utf-8'))
        self.assertEqual(len(m['conditions']),150)
        self.assertEqual(len(m['drugs']),77)
        self.assertEqual(len(m['organisms']),13)
        profile={}
        for line in open(os.path.join(ROOT,'data-src','condition_profile.txt'),encoding='utf-8'):
            if line.startswith('CON:'):
                p=[x.strip() for x in line.strip().split('|')]; profile[p[0]]=p[1:]
        for c in m['conditions']:
            self.assertIn(c['entity_id'],profile)
            self.assertEqual('|'.join(profile[c['entity_id']]),c['profile'])
    def test_manifest_sources_present(self):
        m=json.load(open(os.path.join(ROOT,'data-src','v44_p1_manifest.json'),encoding='utf-8'))
        drugs={'drugs':[],'count':0}
        for _pf in ('pharma.json','pharma_2.json','pharma_3.json','pharma_4.json'):
            _d=json.load(open(os.path.join(ROOT,'data-src',_pf),encoding='utf-8'))
            drugs['drugs'].extend(_d['drugs']); drugs['count']+=_d['count']
        self.assertEqual(drugs['count'],len(drugs['drugs']))
        self.assertTrue({x['name'] for x in m['drugs']} <= {d['generic_name'] for d in drugs['drugs']})
        orgs=json.load(open(os.path.join(ROOT,'data-src','organisms.json'),encoding='utf-8'))
        self.assertTrue({x['name'] for x in m['organisms']} <= {o['name'] for o in orgs['organisms']})
if __name__=='__main__': unittest.main()

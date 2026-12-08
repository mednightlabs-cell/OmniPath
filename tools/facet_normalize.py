#!/usr/bin/env python3
"""Builder-level facet/hierarchy normalisation for OmniPath (v48 data audit).

Pure functions only: no clinical content is authored here. Every value returned
is either (a) a canonical spelling of a value already present in the source,
(b) a display label for a code already present, or (c) an index facet derived
from the presence of a source section/field that already describes that
concept. Source JSON is never rewritten; tools/build_knowledge.py applies
these mappings while compiling facets, so IDs and source wording stay intact.
"""
import collections
import re

from kb_common import norm, slug

# ── canonical spelling of free-form facet values ─────────────────────────────
def canonical_map(counter):
    """{variant: canonical} grouping variants that differ only in case,
    punctuation, spacing or accents (kb_common.norm). The canonical spelling
    is the most frequent variant; ties break to the lexicographically smallest
    spelling so the result is deterministic regardless of input order."""
    groups = collections.defaultdict(list)
    for value in counter:
        if value and str(value).strip():
            groups[norm(str(value))].append(value)
    out = {}
    for variants in groups.values():
        canonical = min(variants, key=lambda v: (-counter[v], str(v)))
        for v in variants:
            out[v] = canonical
    return out


def canonical_by_slug(names):
    """{slug: canonical name} for drug class/subclass names, where the same
    class is spelled with different case/hyphenation in different records
    (e.g. 'Lipid Modifying Drug' vs 'Lipid-modifying Drug'). Entity IDs are
    already slug-based, so this only fixes which spelling names the entity."""
    counter = collections.Counter(n for n in names if n)
    groups = collections.defaultdict(list)
    for name in counter:
        groups[slug(name)].append(name)
    return {key: min(variants, key=lambda v: (-counter[v], v))
            for key, variants in groups.items()}


# ── organisms: type / category hierarchy ─────────────────────────────────────
# Raw codes stay in the 'pathogenType' and 'category' facets (the app filters
# on them); these labels are added alongside as 'organism_type',
# 'category_label' and 'category_group' so a UI can group categories under
# their parent without hard-coding the taxonomy.
ORGANISM_TYPE_LABEL = {
    'bacteriology': 'Bacteriology',
    'virology': 'Virology',
    'mycology': 'Mycology',
    'parasitology': 'Parasitology',
}

CATEGORY_LABEL = {
    # bacteriology
    'Gb-Cocci': 'Gram-positive cocci',
    'Gb-Bacilli': 'Gram-positive bacilli',
    'Gb-Branching': 'Gram-positive branching bacteria',
    'Mycobacteria': 'Mycobacteria',
    'Gn-Cocci': 'Gram-negative cocci',
    'Gn-Bacilli': 'Gram-negative bacilli',
    'Gn-Coccobacilli': 'Gram-negative coccobacilli',
    'Comma-shaped': 'Comma-shaped bacteria',
    'Spirochetes': 'Spirochetes',
    'Atypicals': 'Atypical bacteria',
    # virology
    'envelopedDNAViruses': 'Enveloped DNA viruses',
    'nakedDNAViruses': 'Non-enveloped DNA viruses',
    'envelopedRNAViruses': 'Enveloped RNA viruses',
    'nakedRNAViruses': 'Non-enveloped RNA viruses',
    'prions': 'Prions',
    # mycology
    'Systemic': 'Systemic mycoses',
    'Subcutaneous': 'Subcutaneous mycoses',
    'Cutaneous': 'Cutaneous mycoses',
    'Superficial': 'Superficial mycoses',
    'Opportunistic Yeasts': 'Opportunistic yeasts',
    'Opportunistic Molds': 'Opportunistic moulds',
    # parasitology
    'protozoa_IntestinalAmoebae': 'Intestinal amoebae',
    'protozoa_IntestinalFlagellates': 'Intestinal flagellates',
    'protozoa_IntestinalCoccidia': 'Intestinal coccidia',
    'protozoa_IntestinalCiliates': 'Intestinal ciliates',
    'protozoa_IntestinalOther': 'Other intestinal protozoa',
    'protozoa_UrogenitalFlagellates': 'Urogenital flagellates',
    'protozoa_Apicomplexa': 'Apicomplexa',
    'protozoa_Malaria': 'Malaria parasites',
    'protozoa_Leishmaniasis': 'Leishmania',
    'protozoa_AfricanTrypanosomiasis': 'African trypanosomes',
    'protozoa_AmericanTrypanosomiasis': 'American trypanosomes',
    'protozoa_Babesiosis': 'Babesia',
    'protozoa_FreeLivingAmoebae': 'Free-living amoebae',
    'helminths_Nematodes': 'Nematodes (roundworms)',
    'helminths_Hookworms': 'Hookworms',
    'helminths_Trematodes': 'Trematodes (flukes)',
    'helminths_Cestodes': 'Cestodes (tapeworms)',
    'helminths_FilarialNematodes': 'Filarial nematodes',
    'ectoparasites_Mites': 'Mites',
    'ectoparasites_Lice': 'Lice',
    'ectoparasites_Fleas': 'Fleas',
    'ectoparasites_Myiasis': 'Myiasis-causing flies',
    'ectoparasites_BedBugs': 'Bed bugs',
}

_CATEGORY_GROUP_PREFIX = (
    ('Gb-', 'Gram-positive bacteria'),
    ('Gn-', 'Gram-negative bacteria'),
    ('protozoa_', 'Protozoa'),
    ('helminths_', 'Helminths'),
    ('ectoparasites_', 'Ectoparasites'),
)


def category_group(pathogen_type, category):
    """Parent group of an organism category, derived from the category code
    itself (prefix) or, for the flat mycology/virology lists, the type."""
    for prefix, group in _CATEGORY_GROUP_PREFIX:
        if category.startswith(prefix):
            return group
    if category in ('envelopedDNAViruses', 'nakedDNAViruses'):
        return 'DNA viruses'
    if category in ('envelopedRNAViruses', 'nakedRNAViruses'):
        return 'RNA viruses'
    if category == 'prions':
        return 'Prions'
    if pathogen_type == 'mycology':
        return 'Fungi'
    if pathogen_type == 'bacteriology':
        return 'Other bacteria'
    return ORGANISM_TYPE_LABEL.get(pathogen_type, pathogen_type)


def organism_derived_facets(record):
    """Index facets derived from sections/facets the record already carries.

    Resistance: each specialty record has a dedicated resistance section
    (antimicrobialResistance / antiviralResistance / antiparasiticResistance,
    or management.antimicrobialResistance for fungi); the vocabulary options
    for those concepts were previously zero-count because the facet was never
    emitted. This indexes the existing section, it does not add a claim.
    Parent concepts: enzymatic inactivation is drug inactivation, and a target
    mutation is a target alteration, so the parent option is emitted too.
    Replication: a dimorphic morphology facet implies the dimorphic cycle
    concept; viruses and records already tagged intracellular imply obligate
    intracellular replication."""
    out = []
    if record.get('antimicrobialResistance'):
        out.append(('resistance', 'antimicrobial_resistance'))
    if record.get('antiviralResistance'):
        out.append(('resistance', 'antiviral_resistance'))
    if record.get('antiparasiticResistance'):
        out.append(('resistance', 'antiparasitic_resistance'))
    management = record.get('management')
    if isinstance(management, dict) and management.get('antimicrobialResistance'):
        out.append(('resistance', 'antifungal_resistance'))
    facets = record.get('facets') or {}
    resistance = set(facets.get('resistance') or [])
    if 'enzymatic_inactivation' in resistance:
        out.append(('resistance', 'drug_inactivation'))
    if 'target_mutation' in resistance:
        out.append(('resistance', 'target_alteration'))
    morphology = set(facets.get('morphology') or [])
    if 'dimorphic' in morphology:
        out.append(('replication', 'dimorphic_cycle'))
    if record.get('pathogenType') == 'virology' or 'intracellular' in morphology:
        out.append(('replication', 'obligate_intracellular'))
    return out


# ── drugs: population / route derivation ─────────────────────────────────────
def populations_in(text):
    """Population labels named in a dosing/indication population string."""
    low = (text or '').lower()
    out = set()
    if 'neonat' in low:
        out.add('Neonate')
    if re.search(r'child|infant|paediatric|pediatric|adolescent', low):
        out.add('Child')
    if 'adult' in low:
        out.add('Adult')
    if 'elderly' in low:
        out.add('Elderly')
    return out


_ROUTE_PATTERNS = (
    (r'inject|infusion|intraven|intramusc|subcut|\biv\b|vial|ampoule|syringe|pen\b',
     'Injection / infusion'),
    (r'tablet|capsule|oral|syrup|suspension|granule|sachet|lozenge|chewable|'
     r'dispersible|elixir|liquid|powder for oral|linctus|tincture|effervescent|'
     r'sublingual|orodispersible|mouthwash|gargle', 'Oral'),
    (r'cream|ointment|gel|lotion|topical|shampoo|paste|foam|spray|patch|plaster|scalp',
     'Topical / transdermal'),
    (r'inhal|nebul|aerosol|turbohaler|accuhaler|mdi', 'Inhaled'),
    (r'rectal|enema|suppositor|pessary|vaginal', 'Rectal / vaginal'),
    (r'eye|ear|nasal|ophthalm|drops', 'Eye / ear / nose'),
    (r'\bimplant\b', 'Implant'),
    (r'instillation', 'Instillation'),
)


def route_labels(formulation, route):
    """Route/formulation facet labels for one dosing row. The first six labels
    are the historical vocabulary; Implant/Instillation are added only where
    the formulation says so explicitly (previously those rows matched nothing
    and the drug vanished from every route filter)."""
    text = ((formulation or '') + ' ' + (route or '')).lower()
    return [label for pattern, label in _ROUTE_PATTERNS if re.search(pattern, text)]

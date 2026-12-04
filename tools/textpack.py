"""Text-pack codec shared by the database builder and its tests.

Format (documented once here, implemented once in KnowledgeDb.kt `TextPack`):

    group  = UTF-8 texts joined by U+001E (record separator), in k_section.pack_idx order
    stored = zlib stream of `group` compressed WITH a preset dictionary (text_dict.body)

Why: bodies are short (~370 bytes), so compressing each alone wastes most of zlib's gain.
One stream per entity plus a corpus dictionary compresses the same text ~45% smaller than
per-section zlib and needs one inflate per page view (the app caches the result).
"""
import zlib

SEP = '\x1e'
DICT_BYTES = 32768           # zlib's maximum window; larger dictionaries are ignored
LEVEL = 9


def join(texts):
    for t in texts:
        if SEP in t:
            raise ValueError('record separator inside section text')
    return SEP.join(texts)


def split(group):
    return group.split(SEP)


def compress(text, zdict):
    co = zlib.compressobj(LEVEL, zlib.DEFLATED, 15, 9, zlib.Z_DEFAULT_STRATEGY, zdict)
    return co.compress(text.encode('utf-8')) + co.flush()


def decompress(blob, zdict):
    do = zlib.decompressobj(15, zdict)
    return (do.decompress(blob) + do.flush()).decode('utf-8')


def train_dictionary(groups, size=DICT_BYTES):
    """Deterministic dictionary: real corpus text beats synthetic n-gram lists for zlib (it keeps
    the phrase context the matcher needs). Takes the head of entity texts at an even stride,
    tries a few (stride, head length) shapes and keeps the one that packs the corpus smallest.
    `groups` is a list of entity texts in a stable order. Best text goes last (nearest bytes)."""
    groups = list(groups)
    best = None
    for head in (700, 1200, 2000):
        take = max(1, size // head)
        step = max(1, len(groups) // take)
        zd = ''.join(g[:head] for g in groups[::step][:take]).encode('utf-8')[-size:]
        cost = sum(len(compress(g, zd)) for g in groups)
        if best is None or cost < best[0]:
            best = (cost, zd)
    return best[1]

# Subsets Noto Serif SC Bold to the characters of the Simplified Chinese UI strings, for the serif titles.
# Characters outside the subset fall back to the system font.
#
# Usage: python scripts/subset-title-font.py <NotoSerifSC-Bold.otf>
# Source: https://github.com/notofonts/noto-cjk/raw/main/Serif/SubsetOTF/SC/NotoSerifSC-Bold.otf
# Needs fonttools (pip install fonttools).

import pathlib
import re
import sys
from html import unescape

from fontTools import subset

root = pathlib.Path(__file__).resolve().parent.parent
strings = root / 'i18n/src/commonMain/moko-resources'
text = set(chr(c) for c in range(0x20, 0x7F))
for path in [strings / 'zh-rCN/strings.xml', strings / 'zh-rCN/plurals.xml', strings / 'base/strings.xml']:
    for value in re.findall(r'>([^<]*)<', path.read_text(encoding='utf-8')):
        text.update(unescape(value))

output = root / 'presentation-core/src/main/res/font/noto_serif_sc_bold.otf'
output.parent.mkdir(parents=True, exist_ok=True)
options = subset.Options()
options.layout_features = ['*']
options.name_IDs = ['*']
options.notdef_outline = True
font = subset.load_font(sys.argv[1], options)
subsetter = subset.Subsetter(options)
subsetter.populate(text=''.join(sorted(text)))
subsetter.subset(font)
subset.save_font(font, str(output), options)
print(f'{len(text)} characters, {output.stat().st_size // 1024} KB')

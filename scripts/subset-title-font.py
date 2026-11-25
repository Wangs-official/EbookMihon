# Subsets Noto Serif SC Bold for the serif titles: every GB2312 character, kana and common punctuation, plus the
# characters of the UI strings. Titles also show book and category names, and a character outside the subset falls
# back to the system font in the middle of a title.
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
text.update(chr(c) for c in range(0xA0, 0x180))
for start, end in [(0x2000, 0x206F), (0x3000, 0x30FF), (0xFF00, 0xFFEF)]:
    text.update(chr(c) for c in range(start, end + 1))
for high in range(0xA1, 0xF8):
    for low in range(0xA1, 0xFF):
        try:
            text.update(bytes([high, low]).decode('gb2312'))
        except UnicodeDecodeError:
            pass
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
# The line box puts the ideographic em box (typo ascender to descender) below its middle, so single line titles
# that are centred with LineHeightStyle sit low next to icons. Centre the line box on the em box instead.
os2, hhea = font['OS/2'], font['hhea']
height = hhea.ascent - hhea.descent
middle = (os2.sTypoAscender + os2.sTypoDescender) // 2
hhea.ascent = os2.usWinAscent = middle + height // 2
hhea.descent = -(height - height // 2 - middle)
os2.usWinDescent = -hhea.descent
subset.save_font(font, str(output), options)
print(f'{len(text)} characters, {output.stat().st_size // 1024} KB')

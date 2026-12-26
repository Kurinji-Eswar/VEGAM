"""Static draft-resource checks, NOT language review or layout/accessibility validation."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
def load(folder):
    nodes = ET.parse(root / f'app/src/main/res/{folder}/strings.xml').getroot()
    entries = {n.attrib['name']: n.text or '' for n in nodes}
    assert len(entries) == len(nodes), 'Duplicate string name'
    return entries
english, tamil = load('values'), load('values-ta')
assert english.keys() == tamil.keys(), 'Draft Tamil and English key sets differ'
for key, value in english.items():
    slots = lambda text: sorted(re.findall(r'%\d+\$[ds]', text))
    assert slots(value) == slots(tamil[key]), f'Format placeholders differ: {key}'
assert 'Unreviewed draft' in english['draft_tamil']
assert 'இல்லை' in tamil['assistant_unavailable']
print(f'PASS: {len(english)} English/draft-Tamil keys; matching format placeholders and visible draft notice.')
print('NOT VALIDATED: translation quality, spoken recordings, TalkBack or rendered layouts.')

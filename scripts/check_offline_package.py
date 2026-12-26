#!/usr/bin/env python3
"""Fail closed on outbound permissions; validates merged manifest, not source only."""
import hashlib
import json
from pathlib import Path
import sys
import xml.etree.ElementTree as ET
manifest = Path(sys.argv[1]) if len(sys.argv) > 1 else Path('app/build/intermediates/merged_manifests/offlineDemoDebug/processOfflineDemoDebugManifest/AndroidManifest.xml')
root = ET.parse(manifest).getroot()
ns = '{http://schemas.android.com/apk/res/android}'
permissions = {n.get(ns+'name') for n in root.findall('uses-permission')}
forbidden = {'android.permission.INTERNET', 'android.permission.SEND_SMS', 'android.permission.CALL_PHONE'}
assert not permissions & forbidden, permissions & forbidden
application = root.find('application')
assert application is not None and application.get(ns+'allowBackup') == 'false'
assert application.find('activity').get(ns+'name') == 'com.vegam.MainActivity'
print('PASS: merged manifest excludes Internet, SMS and phone-call permissions; backup disabled.')
for name in ('demo_corridor.geojson', 'demo_incident.json'):
    source = Path('design/fixtures') / name
    asset = Path('app/src/main/assets') / name
    assert source.read_bytes() == asset.read_bytes()
    json.loads(asset.read_text())
    print(f'PASS: bundled {name}: SHA256 {hashlib.sha256(asset.read_bytes()).hexdigest()}')

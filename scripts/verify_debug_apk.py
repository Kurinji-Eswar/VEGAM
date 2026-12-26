"""Inspect the shipped debug artifact independently of build intermediates."""
from pathlib import Path
import argparse, hashlib, os, re, subprocess, zipfile

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument("--sdk", default=os.getenv("ANDROID_HOME") or os.getenv("ANDROID_SDK_ROOT"))
parser.add_argument("--apk", type=Path, default=root/"app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk")
parser.add_argument("--instrumentation", action="store_true", help="Verify the test APK target, schemas and permissions instead of the app launcher/assets")
parser.add_argument("--connected-pilot", action="store_true", help="Validate pilot package/permission boundary; external messaging permissions remain forbidden")
args = parser.parse_args()
if not args.sdk:
    parser.error("Supply --sdk or ANDROID_HOME")
build_tools = Path(args.sdk)/"build-tools"
def usable(path):
    return path.is_dir() and all((path/name).is_file() for name in
        (("aapt.exe", "apksigner.bat") if os.name == "nt" else ("aapt", "apksigner")))
preferred = build_tools/"34.0.0"
installed = [path for path in build_tools.iterdir() if usable(path)] if build_tools.is_dir() else []
if not installed:
    raise SystemExit("FAIL: no Android SDK build-tools directory with aapt and apksigner")
tools = preferred if usable(preferred) else sorted(installed, key=lambda p: tuple(int(n) for n in re.findall(r"\d+", p.name)))[-1]
print("Build tools", tools.name)

def run(name, *params):
    suffix = (".bat" if name == "apksigner" else ".exe") if os.name == "nt" else ""
    return subprocess.check_output([str(tools/(name+suffix)), *params], text=True, encoding="utf8", errors="replace")

def check(ok, detail):
    if not ok:
        raise SystemExit("FAIL: "+detail)
    print("PASS: "+detail)

apk = args.apk.resolve()
print("SHA256", hashlib.sha256(apk.read_bytes()).hexdigest())
run("apksigner","verify",str(apk))
print("PASS: APK signature integrity")
info = run("aapt","dump","badging",str(apk))
if args.instrumentation:
    expected_test = "in.vegam.demo.pilot.test" if args.connected_pilot else "in.vegam.demo.test"
    check(f"package: name='{expected_test}'" in info, "instrumentation package declaration")
else:
    expected = "in.vegam.demo.pilot" if args.connected_pilot else "in.vegam.demo"
    launcher = "com.vegam.pilot.PilotActivity" if args.connected_pilot else "com.vegam.MainActivity"
    check(f"package: name='{expected}'" in info and f"launchable-activity: name='{launcher}'" in info, "variant package and launcher declaration")
xml = run("aapt","dump","xmltree",str(apk),"AndroidManifest.xml")
if args.instrumentation:
    expected_target = r"in\.vegam\.demo\.pilot" if args.connected_pilot else r"in\.vegam\.demo"
    check(re.search(r'android:targetPackage[^\n]*="' + expected_target + r'"', xml), "instrumentation targets selected app variant")
else:
    check(re.search(r"android:allowBackup.*\(type 0x12\)0x0\s*$",xml,re.M), "backup disabled")
permissions = re.findall(r"android\.permission\.([A-Z_]+)\b", xml)
if args.instrumentation:
    check(not any(p in {"CALL_PHONE", "SEND_SMS"} for p in permissions), "instrumentation excludes external messaging permissions")
elif args.connected_pilot:
    check("INTERNET" in permissions, "connected pilot has Internet permission")
    check(not any(p in {"CALL_PHONE", "SEND_SMS"} for p in permissions), "connected pilot excludes external messaging permissions")
else:
    check(not any(p in {"INTERNET", "CALL_PHONE", "SEND_SMS"} for p in permissions), "offline demo has no Internet, call or SMS permission")
with zipfile.ZipFile(apk) as z:
    check(z.testzip() is None,"archive CRC")
    if args.instrumentation:
        for version in (1, 2, 3):
            name = f"com.vegam.data.DemoDatabase/{version}.json"
            check(z.read("assets/"+name)==(root/"app/schemas"/name).read_bytes(), f"schema {version} matches exported source")
    for name in (() if args.instrumentation or args.connected_pilot else ("demo_corridor.geojson","demo_incident.json")): 
        path = "assets/"+name
        check(z.namelist().count(path)==1 and z.read(path)==(root/"design/fixtures"/name).read_bytes(), name+" matches design")

#!/usr/bin/env python3
"""Rebuild, check, and run VEGAM's offline demo acceptance suites on one Android device.

The default preserves app data. --reset-demo-data clears only in.vegam.demo and is
required when rerunning the UI pipeline against an already-used installation.
"""

import argparse
import datetime as dt
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import zipfile
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "app/build/outputs/apk/offlineDemo/debug/app-offlineDemo-debug.apk"
TEST_APP = ROOT / "app/build/outputs/apk/androidTest/offlineDemo/debug/app-offlineDemo-debug-androidTest.apk"
RUNNER = "in.vegam.demo.test/androidx.test.runner.AndroidJUnitRunner"
PIPELINE = "com.vegam.MainPipelineDeviceTest"


def run(label: str, command: list[str], report: dict, *, env=None, timeout=600):
    print(f"[{label}] {' '.join(command)}", flush=True)
    try:
        result = subprocess.run(command, cwd=ROOT, env=env, text=True,
                                stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                timeout=timeout, check=False)
        output, code = result.stdout, result.returncode
    except (OSError, subprocess.TimeoutExpired) as exc:
        output, code = str(exc), 125
    report["steps"].append({"name": label, "command": command, "exit_code": code,
                            "output_tail": output[-4000:]})
    print(output[-1500:], flush=True)
    return code == 0, output


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--sdk", type=Path, default=Path(os.environ.get("ANDROID_HOME", "")))
    parser.add_argument("--adb", default=shutil.which("adb") or "adb")
    parser.add_argument("--serial", help="Required when more than one Android device is online")
    parser.add_argument("--reset-demo-data", action="store_true",
                        help="Clear only in.vegam.demo data before UI testing")
    parser.add_argument("--unit-only", action="store_true", help="Do not install or use a phone")
    parser.add_argument("--online-gradle", action="store_true",
                        help="Allow Gradle to resolve dependencies on a fresh CI runner")
    args = parser.parse_args()
    stamp = dt.datetime.now(dt.timezone.utc).strftime("%Y%m%dT%H%M%SZ")
    evidence = ROOT / "docs/evidence/automation"
    evidence.mkdir(parents=True, exist_ok=True)
    report = {"started_utc": stamp, "steps": [], "device": None}
    report_path = evidence / f"{stamp}.json"

    try:
        # Run cheap checks even when a toolchain or phone is unavailable.
        ok, _ = run("localisation", [sys.executable, "scripts/check_localisation.py"], report)
        if not ok:
            return 2

        jdk = shutil.which("javac")
        sdk = args.sdk if str(args.sdk) != "." else None
        if not jdk or not sdk or not (sdk / "platforms").is_dir():
            report["build_blocker"] = "JDK (javac) or Android SDK not available in this shell"
            return 2
        env = os.environ.copy()
        env["ANDROID_HOME"] = str(sdk)
        build = ["bash", "gradlew", "-PvegamOfflineOnly"]
        if not args.online_gradle:
            build.append("--offline")
        build += [":core:test", ":app:assembleOfflineDemoDebug",
                 ":app:assembleOfflineDemoDebugAndroidTest", ":app:lintOfflineDemoDebug"]
        ok, _ = run("jvm-build-lint", build, report, env=env, timeout=1200)
        if not ok:
            report["build_blocker"] = "Gradle unit/build/lint step failed; see output_tail"
            return 2
        xml_files = sorted((ROOT / "core/build/test-results/test").glob("TEST-*.xml"))
        counts = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
        for xml_file in xml_files:
            suite = ET.parse(xml_file).getroot()
            for key in counts:
                counts[key] += int(suite.get(key, "0"))
        report["jvm_tests"] = {**counts, "suites": len(xml_files)}
        if counts["tests"] == 0 or counts["failures"] or counts["errors"] or counts["skipped"]:
            report["build_blocker"] = "JVM XML reports absent or contain failure/error/skip"
            return 2
        ok, _ = run("offline-package", [sys.executable, "scripts/check_offline_package.py"], report)
        if not ok:
            return 2
        for label, apk, extra in [
            ("demo-apk", APP, []), ("test-apk", TEST_APP, ["--instrumentation"])
        ]:
            ok, _ = run(label, [sys.executable, "scripts/verify_debug_apk.py", "--sdk", str(sdk),
                                "--apk", str(apk), *extra], report)
            if not ok:
                return 2
            with zipfile.ZipFile(apk) as archive:
                bad = archive.testzip()
            if bad:
                report["archive_error"] = f"{apk}: CRC failure in {bad}"
                return 2
        if args.unit_only:
            return 0

        ok, output = run("adb-devices", [args.adb, "devices", "-l"], report, timeout=20)
        if not ok:
            report["device_blocker"] = "ADB could not run"
            return 3
        online = [line.split()[0] for line in output.splitlines()
                  if len(line.split()) >= 2 and line.split()[1] == "device"]
        serial = args.serial or (online[0] if len(online) == 1 else None)
        if not serial or serial not in online:
            report["device_blocker"] = f"Choose an online device with --serial; online={online}"
            return 3
        report["device"] = serial
        adb = [args.adb, "-s", serial]
        for label, apk in [("install-demo", APP), ("install-test", TEST_APP)]:
            ok, _ = run(label, [*adb, "install", "-r", str(apk)], report, timeout=120)
            if not ok:
                return 3
        # These suites use their own databases and do not touch demo history.
        for suite in ("PersistenceTest", "RoomReopenTest", "MigrationTest", "CorridorLoaderTest"):
            ok, output = run(suite, [*adb, "shell", "am", "instrument", "-w",
                                     "-e", "class", f"com.vegam.{suite}", RUNNER],
                             report, timeout=600)
            if not ok or not re.search(r"OK \(\d+ tests?\)", output):
                return 4
        if args.reset_demo_data:
            ok, _ = run("reset-demo-data", [*adb, "shell", "pm", "clear", "in.vegam.demo"], report)
            if not ok:
                return 4
        ok, output = run("main-pipeline-e2e", [*adb, "shell", "am", "instrument", "-w",
                          "-e", "class", PIPELINE, RUNNER], report, timeout=180)
        if not ok or not re.search(r"OK \(\d+ tests?\)", output):
            return 4
        report["result"] = "passed"
        return 0
    finally:
        report_path.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
        print(f"Evidence: {report_path}", flush=True)


if __name__ == "__main__":
    sys.exit(main())

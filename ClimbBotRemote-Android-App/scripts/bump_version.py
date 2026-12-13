#!/usr/bin/env python3
"""Increment the Android version and prepend an English changelog entry.

Usage:
    python bump_version.py "Describe this change"

If no note is supplied, "Routine update" is used.
"""
import datetime
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent.parent
GRADLE = HERE / "app" / "build.gradle"
CHANGELOG = HERE / "CHANGELOG.md"

note = sys.argv[1] if len(sys.argv) > 1 else "Routine update"
text = GRADLE.read_text(encoding="utf-8")

code_match = re.search(r"(versionCode\s+)(\d+)", text)
name_match = re.search(r"(versionName\s+)'([^']+)'", text)
if not code_match or not name_match:
    raise SystemExit("Could not read version fields from app/build.gradle")

old_code = int(code_match.group(2))
old_name = name_match.group(2)
new_code = old_code + 1

parts = old_name.split(".")
try:
    parts[-1] = str(int(parts[-1]) + 1)
except ValueError:
    parts[-1] = "1"
new_name = ".".join(parts)

text = text[:code_match.start()] + code_match.group(1) + str(new_code) + text[code_match.end():]
name_match = re.search(r"(versionName\s+)'([^']+)'", text)
text = text[:name_match.start()] + name_match.group(1) + "'" + new_name + "'" + text[name_match.end():]
GRADLE.write_text(text, encoding="utf-8")

date = datetime.date.today().isoformat()
entry = "## {0} — {1}\n\n### Changed\n\n- {2}\n\n".format(new_name, date, note)
if CHANGELOG.exists():
    old = CHANGELOG.read_text(encoding="utf-8")
    header, _, body = old.partition("\n\n")
    CHANGELOG.write_text(header + "\n\n" + entry + body.lstrip("\n"), encoding="utf-8")
else:
    CHANGELOG.write_text("# Changelog\n\n" + entry, encoding="utf-8")

print("versionCode: {0} -> {1}".format(old_code, new_code))
print("versionName: {0} -> {1}".format(old_name, new_name))
print("changelog:", CHANGELOG)

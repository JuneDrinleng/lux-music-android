"""Allocate Android release version codes using the repository’s existing tags."""

import os
import re
import subprocess
import sys
from pathlib import Path

VERSION = r"(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)"
RELEASE_TAG = re.compile(rf"v{VERSION}(?:-dev\.([1-9]\d*))?")


def git(*args):
    return subprocess.check_output(["git", *args], text=True).strip()


def plan(base, branch, sha):
    match = re.fullmatch(VERSION, base)
    if not match or branch not in {"main", "dev"}:
        raise ValueError("Invalid release version or branch")
    major, minor, patch = version = tuple(map(int, match.groups()))
    if major > 209 or minor > 99 or patch > 99:
        raise ValueError("Release version exceeds the Android versionCode range")

    slots = {}
    for tag in git("tag", "--list", "v*").splitlines():
        tagged = RELEASE_TAG.fullmatch(tag)
        if not tagged:
            continue
        tagged_version = tuple(map(int, tagged.groups()[:3]))
        if tagged_version > version:
            return None
        if tagged_version == version:
            slot = int(tagged[4]) if tagged[4] else 999
            if tagged[4] and slot >= 999:
                raise ValueError(f"Invalid development release tag: {tag}")
            slots[slot] = tag

    if branch == "main":
        slot = 999
        if slot in slots and git("rev-parse", slots[slot] + "^{}") != sha:
            return None
    else:
        if 999 in slots:
            return None
        last = max(slots, default=0)
        slot = last if last and git("rev-parse", slots[last] + "^{}") == sha else last + 1
        if slot >= 999:
            raise ValueError("Development release slots exhausted; advance stableVersion")

    name = base if branch == "main" else f"{base}-dev.{slot}"
    code = ((major * 100 + minor) * 100 + patch) * 1000 + slot
    return {"tag": "v" + name, "version": name, "code": code}


if __name__ == "__main__":
    value = Path("version.properties").read_text(encoding="utf-8").strip()
    base = value.removeprefix("stableVersion=")
    result = plan(base, os.environ["GITHUB_REF_NAME"], os.environ["GITHUB_SHA"])
    if result:
        for key, value in result.items():
            print(f"{key}={value}")
    else:
        print("No new release version for this commit.", file=sys.stderr)

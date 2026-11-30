#!/usr/bin/env python3
"""Finishes a Metrolist sync on top of Merit.

After `git apply --3way` of upstream's changes:
  * Conflicts in gradle.properties take upstream's lines but keep Merit's appVersion. Upstream's appVersion becomes
    protocolClientVersion, so Listen Together keeps talking the same protocol version as upstream.
  * Every other conflict keeps Merit's side, so Merit's design and renames win over upstream edits to the same lines.
  * User-facing "Metrolist" text in the string catalogs becomes "Merit", except the credits for the Metrolist team.
  * The patch version and Android versionCode go up by one so installed copies offer the update.

Prints the files it resolved, one per line.
"""
import re
import subprocess
import sys
from pathlib import Path

CONFLICT = re.compile(r"^<<<<<<< [^\n]*\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]*\n", re.S | re.M)
KEEP_UPSTREAM_TEXT = ("credits_", "support_prompt_", "merit_about_tagline")


def resolve_properties(ours: str, theirs: str) -> str:
    keep = {}
    for line in ours.splitlines():
        if line.startswith(("appVersion=", "protocolClientVersion=", "# Version of the upstream client")):
            keep[line.split("=", 1)[0]] = line
    out = []
    for line in theirs.splitlines():
        key = line.split("=", 1)[0]
        if key == "appVersion":
            out.append(keep.get("appVersion", line))
            if "# Version of the upstream client" in keep:
                out.append(keep["# Version of the upstream client"])
            out.append("protocolClientVersion=" + line.split("=", 1)[1])
        else:
            out.append(line)
    return "\n".join(out) + "\n"


def resolve_file(path: Path) -> bool:
    text = path.read_text(encoding="utf-8")
    if "<<<<<<< " not in text:
        return False
    if path.name == "gradle.properties":
        text = CONFLICT.sub(lambda m: resolve_properties(m.group(1), m.group(2)), text)
    else:
        text = CONFLICT.sub(lambda m: m.group(1), text)
    path.write_text(text, encoding="utf-8")
    return True


def rebrand_strings(root: Path) -> None:
    pattern = re.compile(r'(<string name="([^"]+)"[^>]*>)(.*?)(</string>)', re.S)
    for catalog in root.glob("shared/src/commonMain/composeResources/values*/strings.xml"):
        text = catalog.read_text(encoding="utf-8")

        def swap(match):
            if match.group(2).startswith(KEEP_UPSTREAM_TEXT):
                return match.group(0)
            return match.group(1) + match.group(3).replace("MetroEQ", "Merit EQ").replace("Metrolist", "Merit") + match.group(4)

        updated = pattern.sub(swap, text)
        if updated != text:
            catalog.write_text(updated, encoding="utf-8")


def bump_version(root: Path) -> str:
    props = root / "gradle.properties"
    text = props.read_text(encoding="utf-8")
    match = re.search(r"^appVersion=(\d+)\.(\d+)\.(\d+)$", text, re.M)
    if not match:
        sys.exit("appVersion not found")
    major, minor, patch = (int(x) for x in match.groups())
    version = f"{major}.{minor}.{patch + 1}"
    props.write_text(text[: match.start()] + f"appVersion={version}" + text[match.end():], encoding="utf-8")
    gradle = root / "androidApp/build.gradle.kts"
    g = gradle.read_text(encoding="utf-8")
    g, count = re.subn(r"versionCode = (\d+)", lambda m: f"versionCode = {int(m.group(1)) + 1}", g, count=1)
    if count != 1:
        sys.exit("versionCode not found")
    gradle.write_text(g, encoding="utf-8")
    return version


def main() -> None:
    root = Path.cwd()
    unmerged = subprocess.run(
        ["git", "diff", "--name-only", "--diff-filter=U"], capture_output=True, text=True, check=True
    ).stdout.split()
    conflicted = [f for f in unmerged if (root / f).is_file()]
    for name in conflicted:
        if resolve_file(root / name):
            print(name)
    for name in unmerged:
        if (root / name).exists():
            subprocess.run(["git", "add", "--", name], check=True)
        else:
            subprocess.run(["git", "rm", "-q", "--cached", "--", name], check=False)
    rebrand_strings(root)
    version = bump_version(root)
    print(f"version={version}", file=sys.stderr)


if __name__ == "__main__":
    main()

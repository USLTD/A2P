#!/usr/bin/env python3
"""Derive publication identity and changelog from the catalog and Git history."""
import argparse
import html
import json
import re
import subprocess
import tomllib
from pathlib import Path

STABLE = re.compile(r"v[0-9]+\.[0-9]+\.[0-9]+")
DEVELOPMENT = re.compile(r"(?:debug-[0-9]+-[0-9]+|v[0-9]+\.[0-9]+\.[0-9]+-[0-9a-f]{12})")
REPO = "https://github.com/USLTD/A2P"


def git(*args):
    return subprocess.check_output(["git", *args], text=True).strip()


def build_info(base, channel, commit, count):
    if not STABLE.fullmatch("v" + base):
        raise ValueError("appVersionName must be MAJOR.MINOR.PATCH")
    if not re.fullmatch(r"[0-9a-f]{40}", commit) or count < 1:
        raise ValueError("Invalid Git revision")
    if channel not in ("stable", "development"):
        raise ValueError("Invalid release channel")
    # Keep both channels ordered, including a stable release of the same commit.
    code = 2 * count + int(channel == "stable")
    if not 1 < code <= 2_100_000_000:
        raise ValueError("Version code exceeds Android limit")
    short_hash = commit[:12]
    version = base if channel == "stable" else f"{base}-{short_hash}"
    return dict(version=version, code=code, tag=f"v{version}",
                short_hash=short_hash, commit=commit)


def previous_release(published, channel, commit):
    # Publication order is not reliable when CI jobs finish out of order.
    # Choose the closest strictly older published ancestor by commit count.
    ancestors = set(git("rev-list", commit).splitlines())
    candidates = []
    for item in published:
        if item["isDraft"]:
            continue
        tag = item["tagName"]
        pre = item["isPrerelease"]
        if pre:
            if channel == "stable" or not DEVELOPMENT.fullmatch(tag):
                continue
        elif not STABLE.fullmatch(tag):
            continue
        try:
            revision = git("rev-parse", "--verify", f"refs/tags/{tag}^{{commit}}")
        except subprocess.CalledProcessError:
            continue
        if revision == commit:
            continue
        if revision not in ancestors:
            if channel == "stable":
                raise ValueError("Stable release must descend from previous stable releases")
            continue
        candidates.append((int(git("rev-list", "--count", revision)), not pre, tag, revision))
    return max(candidates)[2:] if candidates else (None, None)


def notes_for(info, channel, published):
    tag, base = previous_release(published, channel, info["commit"])
    rev_range = f"{base}..{info['commit']}" if base else info["commit"]
    lines = git("log", "--no-merges", "--topo-order", "--format=%H%x09%s", rev_range).splitlines()
    if not lines:
        lines = git("log", "--first-parent", "--format=%H%x09%s", rev_range).splitlines()
    heading = "Stable release" if channel == "stable" else "Development build"
    body = [f"**{heading}** · `{info['version']}`",
            f"Commit: [`{info['short_hash']}`]({REPO}/commit/{info['commit']})",
            "", "## Changes"]
    if tag:
        body.append(f"Since [{tag}]({REPO}/releases/tag/{tag}):")
        body.append("")
    for line in lines[:200]:
        sha, _, subject = line.partition("\t")
        # Display commit subjects as text, not arbitrary Markdown/HTML.
        subject = html.escape(subject).replace("[", r"\[").replace("]", r"\]").replace("`", r"\`")
        body.append(f"- {subject} ([`{sha[:12]}`]({REPO}/commit/{sha}))")
    if len(lines) > 200:
        body.append(f"- … and {len(lines) - 200} more commits.")
    if not lines:
        body.append("- No new commits.")
    if base:
        body.extend(["", f"**Full changelog:** [{tag} → {info['tag']}]({REPO}/compare/{base}...{info['commit']})"])
    else:
        body.extend(["", f"**Full history:** [{info['short_hash']}]({REPO}/commits/{info['commit']})"])
    return "\n".join(body) + "\n"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("channel", choices=("stable", "development"))
    parser.add_argument("--published", type=Path, required=True)
    parser.add_argument("--notes", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--tag")
    args = parser.parse_args()
    base = tomllib.loads(Path("gradle/libs.versions.toml").read_text())["versions"]["appVersionName"]
    info = build_info(base, args.channel, git("rev-parse", "HEAD"), int(git("rev-list", "--count", "HEAD")))
    if args.channel == "stable" and args.tag != info["tag"]:
        raise SystemExit(f"Stable tag must be {info['tag']}")
    if args.channel == "development" and args.tag is not None:
        raise SystemExit("Development tags are generated automatically")
    # Never publish an existing tag pointing at a different commit.
    if info["tag"] in git("tag", "--list", info["tag"]).splitlines():
        if git("rev-parse", f"refs/tags/{info['tag']}^{{commit}}") != info["commit"]:
            raise SystemExit("Release tag points to another commit")
    published = json.loads(args.published.read_text())
    args.notes.write_text(notes_for(info, args.channel, published), encoding="utf-8")
    with args.output.open("a", encoding="utf-8") as output:
        for name, value in info.items():
            output.write(f"{name}={value}\n")


if __name__ == "__main__":
    main()


# SPDX-FileCopyrightText: 2026 Thomas Vincent
# SPDX-License-Identifier: MIT
"""Update the pinned Jenkins plugin manifests that Dependabot cannot read.

Each manifest is resolved against the Jenkins update center for the core
version that loads it, so every pinned version is compatible with that core.
Missing required dependencies are added, and versions are never downgraded.
"""

import argparse
import json
import re
import sys
import urllib.request
from pathlib import Path

UPDATE_CENTER = 'https://updates.jenkins.io/update-center.actual.json?version={core}'
ROOT = Path(__file__).resolve().parents[1]

# (manifest, entry format, file holding the core version, pattern capturing it)
MANIFESTS = [
    ('config/controller-test-plugins.txt', 'gav', 'build.gradle',
     r"def jenkinsLtsVersion = '([0-9.]+)'"),
    ('src/live-test/plugins.txt', 'name', 'src/live-test/Dockerfile',
     r'^FROM jenkins/jenkins:([0-9.]+)-'),
]


def version_key(version):
    """Compare the upstream release first, then the Jenkins build number.

    '4.5.14-269.vfa_2' -> ((4, 5, 14), (269,)) and '1521.v1e47' -> ((1521,), ()),
    so an extra upstream component is never weighed against a build number.
    """
    upstream, _, build = version.partition('-')

    def numbers(text):
        key = []
        for token in text.split('.'):
            if not token.isdigit():
                break
            key.append(int(token))
        return tuple(key)

    return numbers(upstream), numbers(build)


def core_version(path, pattern):
    match = re.search(pattern, (ROOT / path).read_text(), re.MULTILINE)
    if not match:
        raise SystemExit(f'{path}: no Jenkins core version matches {pattern!r}')
    return match.group(1)


def fetch_update_center(core):
    request = urllib.request.Request(UPDATE_CENTER.format(core=core),
                                     headers={'User-Agent': 'jenkins-plugin-manifest-updater'})
    with urllib.request.urlopen(request, timeout=120) as response:
        return json.load(response)['plugins']


def parse(text, kind):
    """Split a manifest into its leading comment block and its entries."""
    header, entries = [], {}
    for line in text.splitlines():
        stripped = line.strip()
        if not stripped or stripped.startswith('#'):
            if entries:
                raise ValueError('comments are only supported above the first entry')
            header.append(line)
            continue
        parts = stripped.split(':')
        if kind == 'gav' and len(parts) == 3:
            group, name, version = parts
        elif kind == 'name' and len(parts) == 2:
            group, (name, version) = None, parts
        else:
            raise ValueError(f'unexpected {kind} entry: {stripped}')
        entries[name] = {'group': group, 'version': version}
    return header, entries


def entry_line(kind, name, entry):
    if kind == 'gav':
        return f"{entry['group']}:{name}:{entry['version']}"
    return f"{name}:{entry['version']}"


def render(header, entries, kind, order):
    lines = list(header) + [entry_line(kind, name, entries[name]) for name in order]
    return '\n'.join(lines) + '\n'


def update(text, kind, plugins):
    """Return the updated manifest text and a list of human-readable changes."""
    header, entries = parse(text, kind)
    original_order = list(entries)
    # A manifest may be sorted by plugin name (the controller-test list puts
    # 'credentials' before 'credentials-binding') or by 'name:version' text (the
    # live-test list puts 'credentials-binding:' first). Keep whichever it uses.
    sort_keys = [lambda name: name, lambda name: f"{name}:{entries[name]['version']}"]
    sort_key = next((key for key in sort_keys if original_order == sorted(original_order, key=key)), None)
    changes = []

    for name, entry in entries.items():
        latest = plugins.get(name)
        if latest is None:
            changes.append(f'{name}: not in the update center, left at {entry["version"]}')
            continue
        if latest['version'] == entry['version']:
            continue
        if version_key(latest['version']) < version_key(entry['version']):
            changes.append(f'{name}: pinned {entry["version"]} is newer than the update center\'s '
                           f'{latest["version"]}, left as is')
            continue
        changes.append(f'{name}: {entry["version"]} -> {latest["version"]}')
        entry['version'] = latest['version']

    pending = list(entries)
    while pending:
        name = pending.pop()
        for dependency in plugins.get(name, {}).get('dependencies', []):
            dep = dependency['name']
            if dependency.get('optional') or dep in entries:
                continue
            if dep not in plugins:
                changes.append(f'{dep}: required by {name} but not in the update center, not added')
                continue
            group = plugins[dep]['gav'].split(':')[0]
            entries[dep] = {'group': group, 'version': plugins[dep]['version']}
            changes.append(f'{dep}: added at {plugins[dep]["version"]} (required by {name})')
            pending.append(dep)

    added = [name for name in entries if name not in original_order]
    order = sorted(entries, key=sort_key) if sort_key else original_order + added
    return render(header, entries, kind, order), changes


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true', help='exit 1 if any manifest is out of date')
    parser.add_argument('--summary', type=Path, help='write a Markdown summary of the changes here')
    args = parser.parse_args(argv)

    summary, stale = [], False
    for manifest, kind, core_file, pattern in MANIFESTS:
        core = core_version(core_file, pattern)
        path = ROOT / manifest
        text = path.read_text()
        new_text, changes = update(text, kind, fetch_update_center(core))
        if new_text != text:
            stale = True
            if not args.check:
                path.write_text(new_text)
        summary.append(f'### `{manifest}` (Jenkins {core})\n')
        summary.extend(f'- {change}' for change in changes) if changes else summary.append('- up to date')
        summary.append('')

    report = '\n'.join(summary)
    print(report)
    if args.summary:
        args.summary.write_text(report)
    return 1 if args.check and stale else 0


if __name__ == '__main__':
    sys.exit(main())

#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
root="$PWD"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
(cd node && npm ci --ignore-scripts --offline --no-audit --no-fund && npm test && node catalog.cjs > "$tmp/node.json")
(cd go && GOPROXY=off GOSUMDB=off go mod verify && GOPROXY=off GOSUMDB=off go test ./... && GOPROXY=off GOSUMDB=off go run . > "$tmp/go.json")
python3 "$root/torrent_integrity.py"
python3 - "$tmp/node.json" "$tmp/go.json" <<'PY'
import json,sys
for path,producer in zip(sys.argv[1:],('node','go')):
    with open(path,'rb') as f: raw=f.read()
    obj=json.loads(raw)
    assert len(raw)<=65536 and obj['format']=='UniversalTV-Extension' and obj['schema']==1 and obj['producer']==producer
    assert obj['entries'] and all(u.startswith('https://') for row in obj['entries'] for u in row['urls'])
print('Both declarative fixture packages validated')
PY

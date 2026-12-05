#!/usr/bin/env python3
"""Measure real catalog connectivity independently of playback. Do not fetch media URLs."""
import json, re, urllib.request, urllib.error, concurrent.futures
from pathlib import Path
registry=json.loads(Path("app/src/main/assets/builtin-providers.json").read_text())
def inspect(p):
    result={"id":p["id"],"type":p["type"],"http":None,"records":None,"playback_verified":0}
    try:
        request=urllib.request.Request(p["url"],headers={"User-Agent":"UniversalTV/0.7.1 catalog audit"})
        with urllib.request.urlopen(request,timeout=20) as r:
            result["http"]=r.status
            raw=r.read(4*1024*1024+1)
            if len(raw)>4*1024*1024:raise ValueError("exceeds Android catalog byte budget")
        text=raw.decode("utf-8-sig")
        if p["type"] in ("channel-directory","nexonic-official","nexonic-vod","m3u"):
            if not text.lstrip().startswith("#EXTM3U"):raise ValueError("invalid M3U header")
            result["records"]=sum(1 for l in text.splitlines() if l.startswith("#EXTINF:"))
        else:
            x=json.loads(text)
            result["records"]=len(x["items"] if isinstance(x,dict) else x)
        result["status"]="catalog_read"
    except urllib.error.HTTPError as e:
        result["http"]=e.code;result["status"]="http_error"
    except Exception as e:result["status"]=type(e).__name__;result["detail"]=str(e)[:200]
    return result
with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
    results=list(pool.map(inspect,[p for p in registry if p.get("enabled")]))
for x in results: print(json.dumps(x,ensure_ascii=False))
Path("catalog-audit.json").write_text(json.dumps(results,ensure_ascii=False,indent=2))

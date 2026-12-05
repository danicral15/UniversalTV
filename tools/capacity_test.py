#!/usr/bin/env python3
"""Synthetic SQLite capacity test, not an Android or network benchmark."""
import sqlite3, time, json, tempfile, os
from pathlib import Path
counts={"movies":100000,"series":20000,"anime":20000,"tv":20000,"radio":50000}
with tempfile.TemporaryDirectory() as d:
 p=os.path.join(d,"catalog.db");c=sqlite3.connect(p)
 c.executescript("CREATE TABLE entries(provider TEXT,id TEXT,cat TEXT,search TEXT,rank INTEGER,media INTEGER,body TEXT,PRIMARY KEY(provider,id)); CREATE INDEX category_rank ON entries(cat,rank,id); CREATE INDEX entry_id ON entries(id); CREATE VIRTUAL TABLE entry_search USING fts4(search, tokenize=unicode61); CREATE TRIGGER entries_ai AFTER INSERT ON entries BEGIN INSERT INTO entry_search(docid,search) VALUES(new.rowid,new.search); END;")
 t=time.monotonic()
 with c:
  for cat,n in counts.items():
   c.executemany("INSERT INTO entries VALUES(?,?,?,?,?,?,?)",((f"p{i%300}",f"{cat}:{i}",cat,f"fixture {cat} {i}",i%3,0,json.dumps({"title":f"fixture {cat} {i}"})) for i in range(n)))
 insert=time.monotonic()-t
 t=time.monotonic()
 hits=c.execute("SELECT count(*) FROM entries WHERE cat=? AND rowid IN (SELECT docid FROM entry_search WHERE entry_search MATCH ?)",("movies",'"fixture"* "99999"*')).fetchone()[0]
 search=(time.monotonic()-t)*1000;t=time.monotonic()
 page=c.execute("SELECT id FROM entries WHERE cat=? GROUP BY id ORDER BY max(media) DESC,min(rank),id LIMIT ? OFFSET ?",("movies",40,99960)).fetchall()
 elapsed=(time.monotonic()-t)*1000
 report={"synthetic_counts":counts,"records":sum(counts.values()),"providers":c.execute("select count(distinct provider) from entries").fetchone()[0],"insert_seconds":round(insert,3),"search_ms":round(search,2),"search_hits":hits,"last_page_ms":round(elapsed,2),"last_page_rows":len(page),"db_bytes":os.path.getsize(p)}
 assert hits==1 and len(page)==40 and report["providers"]==300
 c.close()
print(json.dumps(report,indent=2));Path("capacity-report.json").write_text(json.dumps(report,indent=2))

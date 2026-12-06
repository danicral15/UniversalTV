package main
import("encoding/json";"testing")
func TestCatalog(t *testing.T){p:=catalog();if p["format"]!="UniversalTV-Extension"||p["producer"]!="go"||p["schema"]!=1{t.Fatal("bad schema")};b,e:=json.Marshal(p);if e!=nil||len(b)>65536{t.Fatal("bad size")};if len(p["entries"].([]map[string]any))!=1{t.Fatal("bad entries")}}

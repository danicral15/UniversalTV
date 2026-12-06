package main
import("encoding/json";"os")
func catalog() map[string]any {
 return map[string]any{"format":"UniversalTV-Extension","schema":1,"id":"demo.go","name":"Go fixture","rights":"Public technical sample","producer":"go","version":1,"dependencies":map[string]int{},"entries":[]map[string]any{{"id":"sample","title":"Public sample MP4","category":"movies","urls":[]string{"https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"}}}}
}
func main(){if err:=json.NewEncoder(os.Stdout).Encode(catalog());err!=nil{os.Exit(1)}}

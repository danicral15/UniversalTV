#!/usr/bin/env python3
"""Decode published development streams; report independent of Android playback."""
import json, subprocess, time, urllib.request, urllib.error
from pathlib import Path
SAMPLES = [
 ("Big Buck Bunny VOD DASH","DASH","https://dash.akamaized.net/akamai/bbb_30fps/bbb_30fps.mpd"),
 ("Big Buck Bunny film","MP4","https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
 ("Sintel film","MP4","https://storage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"),
 ("Spring film","WEBM","https://upload.wikimedia.org/wikipedia/commons/a/a5/Spring_-_Blender_Open_Movie.webm"),
 ("Tears of Steel film","WEBM","https://media.xiph.org/tearsofsteel/tears_of_steel_1080p.webm"),
 ("Apple HLS fMP4","HLS","https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8"),
 ("Apple HLS TS","HLS","https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_ts/master.m3u8"),
 ("Google MP4","MP4","https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"),
 ("DASH-IF live","DASH","https://livesim2.dashif.org/livesim2/testpic_2s/Manifest.mpd"),
]
def run():
    result=[]
    for name,kind,url in SAMPLES:
        r={"name":name,"format":kind,"url":url,"http":None,"decoded_frames":0}
        start=time.monotonic()
        try:
            req=urllib.request.Request(url,headers={"Range":"bytes=0-16383","User-Agent":"UniversalTV/0.4 test"})
            with urllib.request.urlopen(req,timeout=12) as response:
                r["http"]=response.status
                r["mime"]=response.headers.get("Content-Type")
                r["sample_bytes"]=len(response.read(16384))
        except urllib.error.HTTPError as e:
            r["http"]=e.code;r["probe_error"]=str(e)
        except Exception as e:
            r["probe_error"]=str(e)
        try:
            p=subprocess.run(["ffmpeg","-hide_banner","-nostdin","-loglevel","error","-rw_timeout","12000000","-i",url,"-map","0:v:0","-t","4","-progress","pipe:1","-nostats","-f","null","-"],capture_output=True,text=True,timeout=50)
            frames=[int(l.split("=")[1]) for l in p.stdout.splitlines() if l.startswith("frame=")]
            r["decoded_frames"]=max(frames,default=0)
            r["ffmpeg_exit"]=p.returncode
            r["status"]="DECODED" if p.returncode==0 and r["decoded_frames"]>0 else "FAILED"
            if p.stderr:r["detail"]=p.stderr[-2000:]
        except Exception as e:
            r["status"]="FAILED";r["detail"]=str(e)
        r["elapsed_seconds"]=round(time.monotonic()-start,2);result.append(r)
        print(json.dumps(r,ensure_ascii=False),flush=True)
    Path("media-results.json").write_text(json.dumps(result,indent=2,ensure_ascii=False),encoding="utf-8")
if __name__=="__main__":run()

"""Bundled educational module. Returns a declarative catalog, not executable downloads."""
import json

def catalog():
    return json.dumps([
        {
            "id": "localruntime:python:mp4",
            "title": "Python local · muestra MP4",
            "category": "documentaries",
            "type": "media",
            "description": "Muestra técnica de Media3. No representa un catálogo comercial.",
            "urls": ["https://storage.googleapis.com/exoplayer-test-media-1/gen-3/screens/dash-vod-single-segment/video-avc-baseline-480.mp4"],
            "credit": "Muestra pública de desarrollo de ExoPlayer"
        }
    ], ensure_ascii=False)

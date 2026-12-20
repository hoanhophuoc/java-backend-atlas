"""Batch transcription for approved audio/video files using faster-whisper.

Run from a Kaggle/Colab notebook cell:
    !python transcribe.py --input /kaggle/input/approved-media \
        --output /kaggle/working/transcripts --model small.en

Only process files the owner has explicitly approved for cloud upload.
Never hardcode secrets. Outputs stay in the working directory and are never
committed to Git.
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

MEDIA_EXTENSIONS = {".mp3", ".mp4", ".m4a", ".wav", ".flac", ".ogg", ".webm", ".mkv"}


def iter_media(root: Path) -> list[Path]:
    return sorted(
        p
        for p in root.rglob("*")
        if p.is_file() and p.suffix.lower() in MEDIA_EXTENSIONS
    )


def transcribe_file(model, path: Path, language: str | None) -> dict:
    segments = []
    for seg in model.transcribe(str(path), language=language):
        segments.append(
            {
                "start": seg.start,
                "end": seg.end,
                "text": seg.text.strip(),
            }
        )
    return {"source": path.name, "segments": segments}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--model", default="small.en")
    parser.add_argument("--language", default=None, help="ISO code, e.g. en or vi")
    parser.add_argument("--device", default="cuda")
    parser.add_argument("--compute-type", default="float16")
    args = parser.parse_args()

    try:
        from faster_whisper import WhisperModel
    except ImportError:
        print("faster-whisper is not installed: pip install faster-whisper")
        return 2

    files = iter_media(args.input)
    if not files:
        print(f"No media files found under {args.input}")
        return 1

    args.output.mkdir(parents=True, exist_ok=True)
    model = WhisperModel(args.model, device=args.device, compute_type=args.compute_type)
    for path in files:
        result = transcribe_file(model, path, args.language)
        out = args.output / f"{path.stem}.json"
        out.write_text(
            json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
        )
        print(f"Wrote {out} ({len(result['segments'])} segments)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

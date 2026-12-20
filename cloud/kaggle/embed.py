"""Batch embedding generation for approved chunks (local model or OpenAI-compatible API).

Example (local model, GPU):
    !python embed.py --input /kaggle/working/chunks.jsonl \
        --output /kaggle/working/embeddings.jsonl --backend local \
        --model intfloat/multilingual-e5-small

Example (API; key read from environment or Kaggle Secrets):
    %env EMBED_API_KEY=...
    !python embed.py --input chunks.jsonl --output embeddings.jsonl \
        --backend api --model text-embedding-3-small

Input JSONL: {"id": "...", "text": "..."} per line (extra fields are preserved).
Output JSONL adds "embedding" (list[float]). Never hardcode API keys.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from pathlib import Path


def read_chunks(path: Path) -> list[dict]:
    rows = []
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line:
            rows.append(json.loads(line))
    return rows


def embed_local(
    texts: list[str], model_name: str, batch_size: int
) -> list[list[float]]:
    from sentence_transformers import SentenceTransformer

    model = SentenceTransformer(model_name)
    vectors = model.encode(texts, batch_size=batch_size, normalize_embeddings=True)
    return [v.tolist() for v in vectors]


def embed_api(texts: list[str], model_name: str, batch_size: int) -> list[list[float]]:
    import urllib.request

    api_key = os.environ.get("EMBED_API_KEY")
    if not api_key:
        raise SystemExit("EMBED_API_KEY is not set")
    base_url = os.environ.get("EMBED_API_BASE", "https://api.openai.com/v1").rstrip("/")
    out: list[list[float]] = []
    for i in range(0, len(texts), batch_size):
        batch = texts[i : i + batch_size]
        payload = json.dumps({"model": model_name, "input": batch}).encode("utf-8")
        req = urllib.request.Request(
            f"{base_url}/embeddings",
            data=payload,
            headers={
                "Authorization": f"Bearer {api_key}",
                "Content-Type": "application/json",
            },
        )
        with urllib.request.urlopen(req, timeout=120) as resp:
            data = json.loads(resp.read().decode("utf-8"))
        items = sorted(data["data"], key=lambda d: d["index"])
        out.extend(item["embedding"] for item in items)
    return out


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--backend", choices=("local", "api"), default="local")
    parser.add_argument("--model", default="intfloat/multilingual-e5-small")
    parser.add_argument("--batch-size", type=int, default=32)
    args = parser.parse_args(argv)

    if not args.input.exists():
        print(f"ERROR: input not found: {args.input}", file=sys.stderr)
        return 2
    rows = read_chunks(args.input)
    if not rows:
        print("No chunks to embed.")
        return 1

    texts = [str(r.get("text", "")) for r in rows]
    if args.backend == "local":
        vectors = embed_local(texts, args.model, args.batch_size)
    else:
        vectors = embed_api(texts, args.model, args.batch_size)
    if len(vectors) != len(rows):
        print("ERROR: embedding count does not match chunk count", file=sys.stderr)
        return 3

    args.output.parent.mkdir(parents=True, exist_ok=True)
    with args.output.open("w", encoding="utf-8") as fh:
        for row, vec in zip(rows, vectors, strict=True):
            row["embedding"] = vec
            fh.write(json.dumps(row, ensure_ascii=False) + "\n")
    print(f"Wrote {len(rows)} embeddings to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

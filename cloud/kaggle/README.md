# Kaggle Notebooks (Primary Cloud Batch)

Primary free GPU target for MinerU PDF parsing, faster-whisper transcription,
and embedding batches.

## Before you start

- Account must be phone-verified (GPU quota requires it).
- Enable GPU accelerator (T4 ×2) in notebook settings.
- Never commit private datasets or book files. A book upload needs explicit
  owner approval and should target a **private** dataset only.
- Store tokens in **Kaggle Secrets**, never in cells.

## Files

- `book_extract.ipynb` — run MinerU on approved PDFs; output JSONL/Markdown to
  `/kaggle/working/extracted/`.
- `transcribe.py` — faster-whisper batch transcription of approved audio/video
  files.
- `embed.py` — batch embeddings with a local sentence-transformers model or an
  API configured via secret env vars.

## qmd `booktexts` embeddings on GPU

Completed on 2026-12-18 with direct `qmd embed` in a Kaggle T4 notebook using the
Vulkan backend: 68,214 chunks from 110 documents in 59m 07s. The prebuilt CUDA backend
fails on Kaggle T4 driver 580 (PTX unsupported toolchain); see
[`../qmd-booktexts-embedding-gpu.md`](../qmd-booktexts-embedding-gpu.md) for the
working setup and the alternative remote-endpoint guide.

## Quota notes (research 2026-12-17)

- ~30 GPU hours/week on T4 ×2.
- Max session ~12 hours; save checkpoints to `/kaggle/working` or Kaggle
  datasets before the limit.
- Working output ~20 GB; download outputs and clean up notebook session.
- Re-check Kaggle's current quota page before starting long runs.

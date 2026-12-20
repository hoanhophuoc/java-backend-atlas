# Cloud Batch Compute (Free-Tier First)

Heavy batch work — PDF parsing with MinerU, audio/video transcription with
faster-whisper, embedding batches — runs on free compute only. Nothing here
uploads books, videos, or personal files. **Get explicit owner approval before
uploading any source material to a cloud notebook.**

## Provider decision

| Rank | Provider | Free allowance (research 2026-12-17) | Limits / notes |
|---|---|---|---|
| 1 | **Kaggle Notebooks** | ~30 GPU h/week (2× T4, 16 GB VRAM each) | Phone-verified account; ~12 h max session; ~20 GB working output; P100 removed 2026-09-15. Do not commit private datasets. |
| 2 | **Google Colab** (Google AI plan) | Plan-dependent compute units (Plus ≈ 50 CCU, Pro ≈ 200 CCU/month) | Colab CCU included since 2026-09-22 per plan terms; sessions recycle; never store secrets in notebook cells. |
| 3 | **AWS** credits | $100 sign-up + $100 activity credits, up to 6 months; SageMaker eligible | New AWS experience: single project Region; check spend limit first. Credits, not a permanent free tier. |
| 4 | **Modal** | ~$30/month starter credit | Requires a card; serverless GPU billed per second. |

Allowance numbers are **ledger entries** — re-check provider pages before
relying on them. Record any change in `sources/registry/versions.yaml` or
`meta/cloud-runbook.md` with a verification date.

## Rules

1. **Consent gate.** No book PDF, EPUB, extracted full text, course video, or
   personal data is uploaded until the owner approves that specific upload.
2. **No secrets.** Do not hardcode tokens/keys in notebooks or scripts. Use
   Kaggle Secrets / Colab Secrets / environment variables; never print them.
3. **Outputs stay local-only.** Extracted text (`sources/books/*/extracted/`) is
   gitignored. Commit metadata/excerpts only.
4. **Cite, do not reproduce.** Excerpts in `sources/excerpts/` are short,
   located quotes; full copyrighted text never enters Git.
5. **Privacy.** Prefer public-domain / official docs on shared infrastructure.
   For copyrighted books, self-host with your own hardware.
6. **Hosted APIs.** MinerU's hosted API (~2,000 pages/day, as of 2026-12-17) is
   suitable for public documents; do not submit copyrighted books without
   permission.
7. **Mandatory cleanup.** Stop runtimes, delete uploaded notebooks/datasets, and
   remove working files after each run.

## Layout

| Path | Purpose |
|---|---|
| `kaggle/book_extract.ipynb` | MinerU extraction notebook template |
| `kaggle/transcribe.py` | faster-whisper transcription batch script |
| `kaggle/embed.py` | Embedding batch script (local model or API) |
| `colab/README.md` | Colab-specific run notes |
| `aws/README.md` | AWS credits / SageMaker checks before use |
| `modal/README.md` | Modal setup notes |
| `../meta/cloud-runbook.md` | Full runbook with checklists |

See `meta/cloud-runbook.md` for step-by-step checklists and verification.

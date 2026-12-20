# Cloud Batch Runbook

Companion to `cloud/README.md`. Everything here assumes **explicit owner
approval** for any specific upload of source material.

## 0. Consent and privacy gate (every run)

- [ ] Owner approved the exact files to upload (write the approval in the
      session log).
- [ ] Files contain no secrets, credentials, or personal data beyond what was
      approved.
- [ ] Copyrighted books are **not** uploaded to shared notebooks or hosted
      APIs; use self-hosted extraction where needed.
- [ ] No tokens in notebook cells; use platform secret stores.

## 1. Choose provider

1. **Kaggle** — 2× T4, ~30 GPU h/week, ~12 h session, ~20 GB output
   (2026-12-17 research).
2. **Colab** — plan-based CCU (Google AI Plus/Pro include CCU since
   2026-09-22); good fallback.
3. **AWS credits** — $100 + $100, up to 6 months, single project Region;
   confirm with `aws freetier get-account-plan-state`.
4. **Modal** — optional, card required; set spend limit first.

Re-verify current quotas/limits before relying on any number above.

## 2. Run recipes

### 2.1 PDF extraction (MinerU) — Kaggle

1. Upload approved PDFs as a private Kaggle dataset.
2. Open `cloud/kaggle/book_extract.ipynb`, attach dataset with GPU T4 ×2.
3. Set `INPUT_DIR` / `OUTPUT_DIR` and run cells.
4. Download `/kaggle/working/extracted/` (JSONL + Markdown per document).
5. Move outputs into `sources/books/<book-id>/extracted/` locally (gitignored).
6. Remove the dataset/notebook outputs.

### 2.2 Transcription (faster-whisper) — Kaggle

```bash
python cloud/kaggle/transcribe.py \
  --input /kaggle/input/approved-media \
  --output /kaggle/working/transcripts \
  --model small.en --language en
```

### 2.3 Embedding batches — Kaggle/Colab

```bash
python cloud/kaggle/embed.py \
  --input /kaggle/working/chunks.jsonl \
  --output /kaggle/working/embeddings.jsonl \
  --backend local --model intfloat/multilingual-e5-small
```

For API backends set `EMBED_API_KEY` via the platform secret store (and
`EMBED_API_BASE` if not OpenAI).

### 2.4 qmd `booktexts` embeddings — Kaggle/Colab GPU + remote endpoint

Completed on 2026-12-18 with direct `qmd embed` on Kaggle T4 via Vulkan (68,214
chunks from 110 documents in 59m 07s). See
[`cloud/qmd-booktexts-embedding-gpu.md`](../cloud/qmd-booktexts-embedding-gpu.md)
for the working setup and the alternative remote-endpoint recipe:

1. Build `llama-server` with CUDA and download `embeddinggemma-300M-Q8_0.gguf`.
2. Start the OpenAI-compatible embeddings server with `--embedding --pooling mean`,
   `--alias embeddinggemma-300m` and `--api-key`.
3. Expose it through an HTTPS tunnel (Cloudflare quick tunnel for a one-off run;
   use a stable URL if the vectors must stay usable, because qmd hashes the endpoint
   into the vector identity).
4. Locally set `.qmd/index.yml` `models.embed` to
   `https://<host>/v1#embeddinggemma-300m`, add `models.embedOptions`
   (`dimensions: 768`, `revision`, `apiKeyEnv: QMD_EMBED_API_KEY`), run `qmd trust`,
   then `npx qmd embed -c booktexts --timeout 0`.

Consent gate applies: only chunks, never whole book files, go to the server; stop the
runtime/tunnel and delete temporary cloud files after the job. qmd remote mode sends
raw text without EmbeddingGemma prompt prefixes, so check retrieval quality.

## 3. After every run

- [ ] Stop the runtime / delete endpoints and volumes.
- [ ] Download needed outputs; do not leave them on cloud storage.
- [ ] Verify no secrets were printed in notebooks or logs.
- [ ] Record date, provider, quota used, and outputs in the session log.
- [ ] If the provider changed limits, update `cloud/README.md` and note it in
      `sources/registry/versions.yaml` only if it relates to a tracked tool.

## 4. Verification status

Quotas and dates in this folder come from research performed 2026-12-17 and
have **not** been re-checked against provider consoles in this session. Treat
them as leads to confirm before booking work.

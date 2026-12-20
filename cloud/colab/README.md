# Google Colab (Secondary)

Use Colab when Kaggle GPU quota is exhausted or when you need a quick CPU/GPU
run. Free/plan compute units (CCU) depend on your Google AI plan — check the
current plan limits before a long job.

## Rules

- Never paste secrets into shared notebook cells; use **Colab Secrets** and
  reference them with `google.colab.userdata.get("KEY")`.
- Only upload material the owner explicitly approved.
- Save checkpoints to Google Drive or download before the runtime recycles.
- Delete the notebook runtime and uploaded files when finished.

## qmd `booktexts` embeddings on GPU

Use the shared guide [`../qmd-booktexts-embedding-gpu.md`](../qmd-booktexts-embedding-gpu.md)
to run a qmd-compatible OpenAI embeddings server (`llama.cpp` + EmbeddingGemma GGUF)
on a Colab GPU runtime and pass its HTTPS endpoint to local qmd via `.qmd/index.yml`.
Use `$WORK=/content`; stop any local `qmd embed` job before switching models. The
completed run used Kaggle T4 with Vulkan; the guide also covers the alternative
remote-endpoint route.

## Reusing the Kaggle scripts

Colab can run the Python scripts in `cloud/kaggle/` directly, or copy the
code cells from `book_extract.ipynb`. Install the same packages:

```python
!pip -q install mineru[core] faster-whisper sentence-transformers
```

Run e.g.:

```python
!python cloud/kaggle/transcribe.py --input /content/approved-media --output /content/transcripts
!python cloud/kaggle/embed.py --input /content/chunks.jsonl --output /content/embeddings.jsonl
```

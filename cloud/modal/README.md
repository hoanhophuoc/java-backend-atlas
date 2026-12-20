# Modal (Optional)

Modal offers a small monthly starter credit (approximately $30/month as
researched 2026-12-17) but requires a payment card on file. Use it only when
Kaggle/Colab/AWS are unsuitable and you accept the billing risk.

## Rules

- Add a hard `timeout` and small `max_containers` on every function; serverless
  GPU is billed per second.
- Store API keys and tokens in Modal Secrets (`modal secret create`), never in
  source.
- Upload only owner-approved files; do not persist book data in Modal volumes.
- Set a workspace spend limit in the Modal dashboard before the first run.

## Minimal pattern

```python
import modal

app = modal.App("bible-batch")
image = modal.Image.debian_slim().pip_install("faster-whisper", "sentence-transformers")


@app.function(image=image, gpu="T4", timeout=1800, max_containers=1)
def transcribe(approved_file_url: str):
    ...
```

Run with `modal run script.py`; delete unused apps and volumes afterwards.

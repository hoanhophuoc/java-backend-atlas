# qmd `booktexts` Embeddings on Kaggle / Colab GPU

Status: **completed on Kaggle GPU on 2026-12-18** using direct `qmd embed` in a
Kaggle T4 notebook with the Vulkan backend.

## Actual run result (2026-12-18)

- Embedded **68,214 chunks from 110 documents in 59m 07s**.
- Final local index: **69,917 vectors total**, **69,733 vectors in `booktexts`**,
  `PRAGMA integrity_check` = `ok`, `qmd vsearch "virtual threads pinning" -c booktexts` works.
- Setup used a private Kaggle dataset with `booktexts/`, `.qmd/index.sqlite` snapshot,
  and a minimal `.qmd/index.yml`. Kaggle mounts it at
  `/kaggle/input/datasets/<user>/<dataset>/`.
- **Do not use the prebuilt CUDA backend on Kaggle T4 with driver 580.** It fails with
  `CUDA error: the provided PTX was compiled with an unsupported toolchain`
  (`ggml_cuda_kernel_can_use_pdl`).
- Working GPU setup:
  ```bash
  apt-get update -qq
  apt-get install -y -qq libvulkan1 libnvidia-gl-580
  VULKAN_DIR=/tools/node/lib/node_modules/@tobilu/qmd/node_modules/@node-llama-cpp/linux-x64-vulkan
  mkdir -p "$VULKAN_DIR"
  curl -fsSL https://registry.npmjs.org/@node-llama-cpp/linux-x64-vulkan/-/linux-x64-vulkan-3.22.3.tgz \
    | tar -xz --strip-components=1 -C "$VULKAN_DIR"
  export QMD_LLAMA_GPU=vulkan
  export QMD_EMBED_PARALLELISM=4
  qmd doctor   # must show: GPU vulkan; devices: 2× Tesla T4
  qmd embed -c booktexts --timeout 0
  ```
- Output `/kaggle/working/index.sqlite` was downloaded, then copied over local
  `.qmd/index.sqlite`. Temporary Kaggle kernel and dataset were deleted after the run.

The rest of this document describes the alternative **remote embedding endpoint**
approach (not used for the completed run above).

## Important limits

- **Consent gate.** Book chunks leave this machine and go to the cloud GPU notebook and
  the tunnel provider. Upload only material the owner explicitly approved. Use a
  private notebook; do not send copyrighted book text to hosted embedding APIs.
- **Protocol compatibility, not identical prompt format.** In qmd 2.9.0, remote
  embeddings send the raw query and `title\ntext` for documents to `POST
  /v1/embeddings`. Local qmd embedding with EmbeddingGemma also adds model-specific
  prompt prefixes (`task: search result | query: ...` and `title: ... | text: ...`).
  `llama-server` does not add those prefixes. Retrieval quality can therefore differ
  from local qmd embeddings; test results before relying on them.
- **Endpoint is part of the vector identity.** qmd 2.9.0 hashes the API base URL, model
  id, dimension and revision into the remote model id. A new quick-tunnel URL changes
  the id and makes the old vectors invisible. Use a stable URL for the whole
  embed-and-query period, or expect to re-embed when the URL changes.
- **Remote queries need the endpoint too.** `vsearch`/`query` embed the query with the
  configured embedding model. If the notebook/tunnel is stopped, restore the local
  model config (and re-embed) or the vector step fails.
- **Local lock.** Only one `qmd embed` job can use `.qmd/index.sqlite`. Stop local
  `qmd embed -c booktexts` before switching models.
- **Secrets.** Keep the API key in Kaggle/Colab Secrets and local environment variables.
  Do not put keys in notebooks, Git, shell history or logs.
- **Cleanup.** Stop the server and tunnel, delete the notebook runtime and any uploaded
  files when the job ends. Remove local temporary copies of the key.

## 1. Prepare the GPU notebook (Kaggle or Colab)

Use a Kaggle notebook with GPU T4 ×2, or a Colab notebook with a GPU runtime. Check the
GPU first:

```bash
nvidia-smi
```

The paths below use `$WORK`: `/kaggle/working` on Kaggle, `/content` on Colab.

### 1.1 Build `llama-server` with CUDA

```bash
export WORK=/content          # use /kaggle/working on Kaggle
git clone --depth 1 https://github.com/ggml-org/llama.cpp "$WORK/llama.cpp"
cmake -S "$WORK/llama.cpp" -B "$WORK/llama.cpp/build" -DGGML_CUDA=ON -DCMAKE_BUILD_TYPE=Release
cmake --build "$WORK/llama.cpp/build" -j "$(nproc)" --target llama-server
```

In a notebook cell prefix shell lines with `!` (or run `%%bash`).

### 1.2 Download the EmbeddingGemma GGUF model

This is the same model family and quantisation as qmd's local default
(`embeddinggemma-300M-Q8_0.gguf`, 768-dimensional vectors):

```bash
mkdir -p "$WORK/models"
curl -L --fail -o "$WORK/models/embeddinggemma-300M-Q8_0.gguf" \
  "https://huggingface.co/ggml-org/embeddinggemma-300M-GGUF/resolve/main/embeddinggemma-300M-Q8_0.gguf"
```

### 1.3 Choose an API key

Create a random key and keep it in the notebook secret store (or set it in the notebook
without printing it). Use the same value later on this machine in
`QMD_EMBED_API_KEY`:

```bash
export EMBED_KEY="$(python3 -c 'import secrets; print(secrets.token_urlsafe(24))')"
```

Do not paste the key into a cell that will be saved with output, and never commit it.
Record the value in your password manager so you can set it locally.

### 1.4 Start the embedding server

```bash
nohup "$WORK/llama.cpp/build/bin/llama-server" \
  -m "$WORK/models/embeddinggemma-300M-Q8_0.gguf" \
  --host 127.0.0.1 --port 8080 \
  --embedding --pooling mean --embd-normalize 2 \
  --alias embeddinggemma-300m \
  -c 2048 -b 2048 -ub 2048 -ngl 99 \
  --api-key "$EMBED_KEY" \
  > "$WORK/llama-server.log" 2>&1 &
```

Wait for readiness, then test the OpenAI-compatible embeddings endpoint inside the
notebook:

```bash
curl -s http://127.0.0.1:8080/health
curl -s http://127.0.0.1:8080/v1/embeddings \
  -H "Authorization: Bearer $EMBED_KEY" \
  -H "Content-Type: application/json" \
  -d '{"model":"embeddinggemma-300m","input":["hello"],"encoding_format":"float"}'
```

Check two things in the response:

1. `"model"` is exactly `embeddinggemma-300m` (qmd rejects a response whose `model`
   does not equal the `#model-id` in the endpoint URI).
2. The embedding vector has 768 values.

If `/health` is not `{"status":"ok"}` yet, wait and check
`$WORK/llama-server.log` before continuing.

### 1.5 Expose the server with an HTTPS tunnel

Inside the notebook, start a Cloudflare quick tunnel (no account needed) and read its
public URL:

```bash
curl -L --fail -o "$WORK/cloudflared" \
  "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64"
chmod +x "$WORK/cloudflared"
nohup "$WORK/cloudflared" tunnel --url http://127.0.0.1:8080 --no-autoupdate \
  > "$WORK/tunnel.log" 2>&1 &
sleep 5
grep -o 'https://[^ ]*trycloudflare.com' "$WORK/tunnel.log" | head -1
```

The quick-tunnel URL is public, but the server still requires `Authorization: Bearer
$EMBED_KEY`. The tunnel provider terminates TLS and can see traffic metadata. For a
long-lived or repeated setup, use a stable named tunnel (Cloudflare named tunnel or
ngrok reserved domain), because qmd's remote vector identity includes the endpoint URL.
Keep the notebook runtime and tunnel alive while embedding and querying; stop both when
finished.

## 2. Point local qmd at the endpoint

Run these steps on this machine.

1. Stop any local embedding job before changing the model:

   ```bash
   pkill -f "qmd embed -c booktexts" || true
   ```

2. Set the local key in an environment variable (do not write it to the repo):

   ```bash
   export QMD_EMBED_API_KEY='<same key as EMBED_KEY>'
   ```

3. Back up the local qmd config, then edit `.qmd/index.yml`:

   ```bash
   cp .qmd/index.yml .qmd/index.yml.local-backup
   ```

   Change only the `models.embed` value and add `models.embedOptions`:

   ```yaml
   models:
     embed: "https://<tunnel-host>/v1#embeddinggemma-300m"
     embedOptions:
       dimensions: 768
       revision: "embeddinggemma-300m-q8_0"
       apiKeyEnv: QMD_EMBED_API_KEY
   ```

   Notes:

   - Keep the other `models` entries (`generate`, `rerank`) as they are.
   - qmd appends `/embeddings` to the base URL, so use `/v1` as shown.
   - The URL must be HTTPS, with no query string or credentials in the URL.
   - The `#embeddinggemma-300m` fragment must match the server `--alias` and the
     response `model` field.
   - `apiKeyEnv` is the **name** of the environment variable, not the key itself.

4. Approve the project-local config if qmd asks. qmd 2.9.0 gates non-default
   `models.embed` values in `.qmd/index.yml`:

   ```bash
   npx qmd trust
   ```

   Review and approve the remote embedding entry. A terminal prompt is required; in
   non-interactive agent/CI runs the custom model is skipped unless
   `QMD_TRUST_LOCAL_CONFIG=1` is set.

5. Test the endpoint from this machine:

   ```bash
   curl -s "https://<tunnel-host>/v1/embeddings" \
     -H "Authorization: Bearer $QMD_EMBED_API_KEY" \
     -H "Content-Type: application/json" \
     -d '{"model":"embeddinggemma-300m","input":["virtual threads"],"encoding_format":"float"}'
   ```

6. Check qmd sees the remote embedding model, then embed only `booktexts`:

   ```bash
   npx qmd status
   npx qmd embed -c booktexts --timeout 0
   ```

   Keep the notebook and tunnel running until this finishes. Check progress with
   `npx qmd status` and test semantic search:

   ```bash
   npx qmd vsearch "virtual threads pinning" -c booktexts -n 3
   npx qmd query 'vec: how do virtual threads handle blocking' --no-rerank
   ```

7. When finished, restore the local config unless you want to keep using the remote
   endpoint:

   ```bash
   cp .qmd/index.yml.local-backup .qmd/index.yml
   ```

   If you restore the local model URI, the remote vectors are not used: qmd's vector
   identity changes back to the local model, so run a local `qmd embed` later if you
   want local vectors for `booktexts`. If you keep the remote config, keep a stable
   endpoint available for queries, or queries that need query embeddings will fail.

## 3. What is stored where

- `.qmd/index.yml` (gitignored): endpoint config; no API key value.
- `.qmd/index.sqlite` (gitignored): local index with the returned vectors.
- `QMD_EMBED_API_KEY`: local environment only; never in Git or notebook output.
- Cloud notebook: temporary server and tunnel; delete the runtime after the job.

## 4. Troubleshooting

- **`Invalid remote embedding URI`**: use `https://host/path/v1#model-id` with no query
  string, credentials or spaces.
- **`Invalid remote embedding response`**: check the response `model` equals the
  `#model-id` fragment and the embedding has 768 values.
- **401/403**: the `Authorization: Bearer` key does not match `--api-key`; confirm the
  env var named by `apiKeyEnv` is exported in the local shell.
- **Connection refused/timeout**: the notebook runtime or tunnel stopped, or the
  quick-tunnel URL changed. Restart the server/tunnel; a new URL is a new vector
  identity.
- **Process killed in notebook**: Kaggle/Colab session limits (for example ~12 h on
  Kaggle) or GPU memory; restart from the last completed documents (qmd skips chunks
  that already have vectors for the same model identity).
- **Slow local job still running**: stop it with `pkill -f "qmd embed -c booktexts"`
  before starting the remote job; qmd allows only one embed job per index.

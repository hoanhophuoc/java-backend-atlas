# Session 2026-12-18 — `booktexts` Embeddings on Kaggle GPU

## Done

- Completed vector embeddings for `booktexts` on Kaggle T4 GPU (Vulkan backend):
  **68,214 chunks from 110 documents in 59m 07s**.
- Prebuilt CUDA backend failed on Kaggle T4 driver 580 with
  `CUDA error: the provided PTX was compiled with an unsupported toolchain`.
  Working setup: `libvulkan1` + `libnvidia-gl-580` and
  `@node-llama-cpp/linux-x64-vulkan@3.22.3` with `QMD_LLAMA_GPU=vulkan` and
  `QMD_EMBED_PARALLELISM=4`. `qmd doctor` reported 2× Tesla T4 with Vulkan.
- Uploaded a private Kaggle dataset with `booktexts/`, `.qmd/index.sqlite` snapshot, and
  a minimal `.qmd/index.yml`; ran `qmd embed -c booktexts --timeout 0`; downloaded
  `/kaggle/working/index.sqlite` (569.4 MB) and replaced local `.qmd/index.sqlite`.
- Verified local index: `PRAGMA integrity_check` = `ok`; 69,917 vectors total, 69,733 in
  `booktexts`; `qmd vsearch "virtual threads pinning" -c booktexts -n 3` returns results.
- Updated cloud docs in `aaeab98` (`cloud/qmd-booktexts-embedding-gpu.md`,
  `cloud/kaggle/README.md`, `cloud/colab/README.md`, `meta/cloud-runbook.md`,
  `meta/update-runbook.md`) with the completed run and Vulkan workaround.
- Deleted temporary Kaggle kernel/dataset resources and local staging files.

## Open / skipped

- No active cloud jobs; future uploads still need explicit owner approval.
- Local full `qmd update` / re-embed not run after this session; booktexts vectors are
  complete for the current corpus hash.
- Phase 1 next chapter remains
  `01-java-25-lts/04-structured-concurrency-scoped-values.md`.

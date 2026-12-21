# Update Runbook (Keeping the Bible Fresh)

## When to run

- On any new GA/LTS release of a covered technology (check release calendars monthly).
- When a source URL returns non-2xx.
- When a reader reports outdated or wrong content.
- Quarterly: full `python3 scripts/verify_kb.py` review.

## Steps

1. **Refresh versions.** For each entry in `sources/registry/versions.yaml`, check the
   official release page/source. Update version, `verified_at`, `source_url`, and
   `status`. Do not guess versions.
2. **Identify affected chapters.** Use `meta/coverage-matrix.md`:
   - Each chapter lists `versions` and `sources`.
   - Each `versions.yaml` entry lists `affects: [chapter ids]` (or query chapters by
     frontmatter `versions` via `scripts/verify_kb.py --affected <key>`).
3. **Mark stale.** Set `status: stale` on affected chapters (keep `verified_at`).
4. **Re-verify changed facts.** Update `sources/excerpts/<topic>.md`, patch chapters,
   rerun code/build tests, independent verification (see authoring protocol).
5. **Run gates.** `python3 scripts/verify_kb.py` and script tests must pass.
6. **Refresh retrieval/site.** `npx qmd update && npx qmd embed`; rebuild `.site/`.
7. **Record.** Update `meta/STATE.md`, session log, and a line in `meta/decisions/` if
   a policy/version pin changed.

## Source health

```bash
python3 scripts/verify_sources.py --check-links
```

Checks `sources/registry/official-sources.yaml` and `sources/registry/versions.yaml`
URLs (polite concurrency, timeout) and reports status. Treat 404/410 as broken;
5xx/429 as transient and retry later.

## Version pin policy

- Pin to the current GA/LTS verified on the date; record the date.
- Never state a version from memory; verify each time.
- When a new LTS arrives, keep previous LTS content until migration guide exists, mark
  affected pages `stale`, and add a migration section.

## Archive policy

- Originals in `/home/phuochoan/BOOKS` are read-only until an archive manifest is
  explicitly approved by the owner.
- `scripts/apply_archive.py` is dry-run by default; `--apply` moves only files listed
  in the manifest into `/home/phuochoan/BOOKS/_Archive/` preserving relative paths.
- Never delete book files.

## Book full-text collection (local-only)

`scripts/build_book_index.py` reads the 104 active extracted in-scope book texts and writes
`sources/booktexts/<book-id>.md` (gitignored). Each PDF page has `## Page N`; detected
chapter headings have `## Chapter: ...`; EPUBs have `## Section N` blocks plus chapter
markers. Rebuild and refresh qmd:

```bash
python3 scripts/build_book_index.py
npx qmd update            # BM25 full-text index for the booktexts collection
npx qmd search "virtual threads" -c booktexts -n 3
npx qmd get qmd://booktexts/<book-id>.md:<line>:<count>
```

Use `qmd search` for book lookup; the local embedding model is too slow for the full
corpus (tens of thousands of chunks), so vector embeddings for `booktexts` are optional
and can be run with `npx qmd embed -c booktexts --timeout 0` (the local job may take
many hours). For a GPU cloud route, see
[`cloud/qmd-booktexts-embedding-gpu.md`](../cloud/qmd-booktexts-embedding-gpu.md): it
records the completed Kaggle T4/Vulkan run and the alternative remote-endpoint
`llama.cpp` server setup. Remote mode uses raw text and ties vectors to the endpoint
URL, so check quality and keep a stable endpoint (or re-embed) before relying on it.

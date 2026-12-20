# Frontmatter Schema

Every Markdown file under `book/` (except `README.md` / `index.md` navigation pages)
must start with YAML frontmatter. Validated by `scripts/verify_kb.py`.

```yaml
---
id: java25.virtual-threads          # stable, unique, dot-separated
title: "Virtual Threads in Java 25 LTS"
part: "01-java-25-lts"              # volume directory name
chapter: 3                          # order inside volume
level: middle                       # junior | middle | senior | staff (max depth)
status: outline                     # outline | research | draft | verified | stale
verified_at: null                   # ISO date (YYYY-MM-DD) when status became verified
versions:
  java: "25"
  spring_boot: "4.2.0"              # omit keys that do not apply
sources: []                         # list of source ids used (registry ids or URLs)
prerequisites: []                   # chapter ids
related: []                         # chapter ids
tags: []
---
```

## Field rules

| Field | Rule |
|---|---|
| `id` | Unique across `book/`. Lowercase letters, digits, `.`, `-`. |
| `title` | Non-empty string. |
| `part` | Must match the directory name under `book/`. |
| `chapter` | Positive integer, unique within `part`. |
| `level` | One of `junior`, `middle`, `senior`, `staff`. |
| `status` | One of `outline`, `research`, `draft`, `verified`, `stale`. |
| `verified_at` | `null` unless `status` is `verified` or `stale`; ISO date if verified. |
| `versions` | Map of ecosystem -> version string; must appear in `versions.yaml` keys. |
| `sources` | List of source ids or `{id, type, locator, url?, page?}` objects. Empty only for `outline`. |
| `prerequisites`/`related` | List of chapter ids (may be empty). |
| `tags` | List of lowercase strings. |

## Status lifecycle

```
outline -> research -> draft -> verified -> stale
                                     ^         |
                                     +---------+ (re-verified after update)
```

- `outline`: structure only, no claims. May have empty `sources`.
- `research`: packet exists; drafting started.
- `draft`: prose exists; not independently verified.
- `verified`: independent verification passed; `verified_at` set; sources non-empty.
- `stale`: a covered version changed or a source broke; must be re-verified and updated.

`scripts/verify_kb.py` enforces schema, allowed values, unique ids, and that
`verified`/`stale` pages have `verified_at`, and that non-outline pages cite at least
one source.

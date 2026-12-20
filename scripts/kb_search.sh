#!/usr/bin/env bash
# Thin wrapper around project-local qmd (BM25 + embeddings + rerank over Markdown).
# Usage: scripts/kb_search.sh search "virtual threads"
#        scripts/kb_search.sh query "how do virtual threads interact with synchronized"
set -euo pipefail
cd "$(dirname "$0")/.."

if [[ ! -d node_modules/@tobilu/qmd ]]; then
  echo "qmd not installed; run: npm install" >&2
  exit 1
fi

if [[ ! -f .qmd/index.yml ]]; then
  npx qmd init >/dev/null
  npx qmd collection add book --name book >/dev/null
  npx qmd collection add sources/excerpts --name excerpts >/dev/null
  npx qmd collection add sources/official --name official >/dev/null
  npx qmd collection add sources/registry --name registry --mask "*.yaml" >/dev/null
fi

exec npx qmd "$@"

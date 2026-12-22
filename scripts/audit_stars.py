"""Audit GitHub starred repositories: classify by category and propose cleanup.

Reads a local JSON dump produced by:

    gh api 'user/starred?per_page=100' --paginate \
      -H 'Accept: application/vnd.github.star+json' > sources/stars/starred.json

It never calls the GitHub API and never unstars anything. Outputs go to
`audits/stars/` and are read-only proposals for owner approval.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from collections import Counter, defaultdict
from datetime import date
from pathlib import Path

from common import stable_id, write_json, write_text

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_INPUT = REPO_ROOT / "sources/stars/starred.json"
DEFAULT_OUT = REPO_ROOT / "audits/stars"
DEFAULT_SUBJECTIVE = DEFAULT_OUT / "subjective-review.json"
TODAY = date(2026, 12, 20)
VERDICTS = {"keep", "unstar"}
STALE_CUTOFF = "2024-12-20"  # two years without a push
RECIPES: dict[str, list[str]] = {
    "java-jvm-backend": [
        "java",
        "jvm",
        "spring",
        "spring-boot",
        "spring-cloud",
        "hibernate",
        "jpa",
        "maven",
        "gradle",
        "quarkus",
        "micronaut",
        "ktor",
        "kotlin",
        "jdk",
        "openjdk",
        "graalvm",
        "jakarta",
        "junit",
        "lombok",
        "netty",
        "vertx",
        "helidon",
        "vaadin",
        "sdkman",
        "grails",
    ],
    "go": ["go", "golang", "go-", "-go", "gin-gonic", "gofiber", "cobra"],
    "rust": ["rust", "cargo", "tokio", "axum", "serde"],
    "c-cpp": ["c++", "cpp", "c-language", "cmake", "llvm", "clang", "c99", "c11"],
    "python": ["python", "django", "flask", "fastapi", "pandas", "numpy", "pytest"],
    "dotnet": [".net", "dotnet", "csharp", "c#", "aspnet", "blazor", "unity"],
    "php": ["php", "laravel", "symfony", "composer", "wordpress", "drupal"],
    "js-ts-frontend-web": [
        "javascript",
        "typescript",
        "react",
        "nextjs",
        "next.js",
        "vue",
        "angular",
        "svelte",
        "node",
        "npm",
        "pnpm",
        "vite",
        "webpack",
        "tailwind",
        "frontend",
        "browser",
        "dom",
        "css",
        "html",
        "deno",
        "bun",
        "electron",
    ],
    "databases-data": [
        "database",
        "postgres",
        "postgresql",
        "mysql",
        "mariadb",
        "sqlite",
        "redis",
        "mongodb",
        "mongo",
        "cassandra",
        "clickhouse",
        "duckdb",
        "sql",
        "orm",
        "jdbc",
        "elasticsearch",
        "opensearch",
        "search",
        "data-engineering",
        "etl",
        "vector-database",
        "timescale",
        "neo4j",
        "graph-database",
        "parquet",
    ],
    "messaging-streaming": [
        "kafka",
        "rabbitmq",
        "pulsar",
        "nats",
        "mqtt",
        "amqp",
        "event-driven",
        "event-sourcing",
        "streaming",
        "flink",
        "spark",
        "cdc",
        "debezium",
        "queue",
    ],
    "cloud-devops-infra": [
        "kubernetes",
        "k8s",
        "docker",
        "container",
        "terraform",
        "opentofu",
        "ansible",
        "helm",
        "cncf",
        "cloud-native",
        "aws",
        "gcp",
        "azure",
        "devops",
        "ci-cd",
        "github-actions",
        "serverless",
        "lambda",
        "infrastructure-as-code",
        "iac",
        "nginx",
        "traefik",
        "service-mesh",
        "istio",
        "envoy",
        "linux",
        "deployment",
        "vagrant",
        "kamal",
        "provisioning",
        "deploy",
        "puppet",
        "cloudfoundry",
        "servicebroker",
        "open-feature",
    ],
    "observability-sre": [
        "observability",
        "monitoring",
        "prometheus",
        "grafana",
        "opentelemetry",
        "otel",
        "tracing",
        "logging",
        "metrics",
        "sre",
        "reliability",
        "incident",
        "jaeger",
        "zipkin",
        "profiling",
        "benchmark",
    ],
    "security": [
        "security",
        "auth",
        "authentication",
        "authorization",
        "oauth",
        "oauth2",
        "oidc",
        "jwt",
        "cryptography",
        "encryption",
        "tls",
        "ssl",
        "vulnerability",
        "pentest",
        "exploit",
        "metasploit",
        "jailbreak",
        "zero-trust",
        "secrets",
        "iam",
        "csrf",
        "xss",
    ],
    "testing-qa": [
        "test",
        "testing",
        "junit",
        "mockito",
        "mock",
        "e2e",
        "end-to-end",
        "playwright",
        "cypress",
        "selenium",
        "testcontainers",
        "fixture",
        "fuzzing",
        "qa",
        "tdd",
    ],
    "ai-ml": [
        "ai",
        "artificial-intelligence",
        "llm",
        "llms",
        "machine-learning",
        "ml",
        "deep-learning",
        "neural",
        "transformer",
        "transformer-models",
        "mcp",
        "model-context-protocol",
        "agent",
        "agents",
        "ai-agents",
        "rag",
        "embedding",
        "embeddings",
        "openai",
        "claude",
        "anthropic",
        "gemini",
        "langchain",
        "vector",
        "inference",
        "fine-tuning",
        "prompt",
        "copilot",
    ],
    "architecture-se": [
        "architecture",
        "software-architecture",
        "design-pattern",
        "design-patterns",
        "ddd",
        "domain-driven-design",
        "microservice",
        "microservices",
        "system-design",
        "modular-monolith",
        "monolith",
        "clean-architecture",
        "cqrs",
        "hexagonal",
        "software-engineering",
        "refactoring",
        "code-review",
        "openapi",
        "swagger",
        "api-specification",
        "api-design",
        "rest-api",
        "graphql",
        "grpc",
        "json-schema",
    ],
    "cs-fundamentals": [
        "algorithm",
        "algorithms",
        "data-structure",
        "data-structures",
        "compiler",
        "compilers",
        "operating-system",
        "operating-systems",
        "networking",
        "tcp",
        "http",
        "distributed-systems",
        "concurrency",
        "parallelism",
        "computer-science",
        "interpreters",
        "math",
        "graph-algorithms",
    ],
    "dev-tools-cli": [
        "cli",
        "command-line",
        "terminal",
        "shell",
        "bash",
        "zsh",
        "git",
        "editor",
        "vim",
        "neovim",
        "emacs",
        "vscode",
        "ide",
        "dotfiles",
        "tmux",
        "tooling",
        "developer-tools",
        "productivity",
        "linter",
        "formatter",
        "build-tool",
        "code-editor",
        "pandoc",
        "cloc",
        "jsonnet",
        "makefile",
        "pre-commit",
    ],
    "mobile-desktop": [
        "android",
        "ios",
        "flutter",
        "swiftui",
        "react-native",
        "desktop",
        "qt",
        "gtk",
        "macos",
        "windows",
        "mobile",
    ],
    "learning-resources": [
        "awesome",
        "awesome-list",
        "tutorial",
        "tutorials",
        "course",
        "courses",
        "roadmap",
        "interview",
        "interview-questions",
        "cheatsheet",
        "cheat-sheet",
        "book",
        "books",
        "learning",
        "learn",
        "guide",
        "handbook",
        "curated",
        "education",
        "examples",
        "awesome-lists",
    ],
}

# Category priority for ties: concrete stack first, meta resources last.
CATEGORY_ORDER = [
    "java-jvm-backend",
    "go",
    "rust",
    "c-cpp",
    "python",
    "dotnet",
    "php",
    "js-ts-frontend-web",
    "databases-data",
    "messaging-streaming",
    "cloud-devops-infra",
    "observability-sre",
    "security",
    "testing-qa",
    "ai-ml",
    "architecture-se",
    "cs-fundamentals",
    "dev-tools-cli",
    "mobile-desktop",
    "learning-resources",
    "other",
]

LANG_CATEGORY = {
    "Java": "java-jvm-backend",
    "Kotlin": "java-jvm-backend",
    "Go": "go",
    "Rust": "rust",
    "C": "c-cpp",
    "C++": "c-cpp",
    "Python": "python",
    "C#": "dotnet",
    "F#": "dotnet",
    "PHP": "php",
    "JavaScript": "js-ts-frontend-web",
    "TypeScript": "js-ts-frontend-web",
    "Vue": "js-ts-frontend-web",
    "HTML": "js-ts-frontend-web",
    "CSS": "js-ts-frontend-web",
    "Swift": "mobile-desktop",
    "Dart": "mobile-desktop",
    "Kotlin ": "java-jvm-backend",
}

_WORD = re.compile(r"[a-z0-9+#.-]+")


def _words(text: str) -> set[str]:
    return set(_WORD.findall(text.lower()))


def classify_repo(repo: dict) -> str:
    """Return one category id from repo metadata (name, description, topics, language)."""
    name = repo.get("name") or ""
    full = repo.get("full_name") or name
    desc = repo.get("description") or ""
    topics = [t.lower() for t in (repo.get("topics") or [])]
    hay = " ".join([name, full, desc] + topics).lower()
    words = _words(hay)

    scores: Counter[str] = Counter()
    for cat, keys in RECIPES.items():
        for key in keys:
            k = key.lower()
            if " " in k or "-" in k or "." in k or "+" in k or "#" in k:
                if k in hay:
                    scores[cat] += 3
            elif k in words:
                scores[cat] += 3
            elif len(k) >= 4 and k in hay:
                scores[cat] += 1
    # Strong signals from language when text is sparse.
    lang = repo.get("language")
    if lang in LANG_CATEGORY and not scores:
        return LANG_CATEGORY[lang]
    if not scores:
        return LANG_CATEGORY.get(lang or "", "other")
    if lang in LANG_CATEGORY:
        scores[LANG_CATEGORY[lang]] += 1
    best = max(scores.values())
    for cat in CATEGORY_ORDER:
        if scores.get(cat) == best:
            return cat
    return "other"


def load_starred(path: Path) -> list[dict]:
    text = path.read_text(encoding="utf-8")
    decoder = json.JSONDecoder()
    items: list = []
    i = 0
    while i < len(text):
        while i < len(text) and text[i].isspace():
            i += 1
        if i >= len(text):
            break
        obj, i = decoder.raw_decode(text, i)
        items.extend(obj if isinstance(obj, list) else [obj])
    records = []
    for item in items:
        repo = item.get("repo", item)
        records.append(
            {
                "full_name": repo.get("full_name") or "",
                "html_url": repo.get("html_url") or repo.get("url") or "",
                "description": (repo.get("description") or "").strip(),
                "language": repo.get("language"),
                "stars": int(repo.get("stargazers_count") or 0),
                "forks": int(repo.get("forks_count") or 0),
                "created_at": repo.get("created_at") or "",
                "pushed_at": repo.get("pushed_at") or "",
                "archived": bool(repo.get("archived")),
                "fork": bool(repo.get("fork")),
                "topics": repo.get("topics") or [],
                "license": (repo.get("license") or {}).get("spdx_id")
                if isinstance(repo.get("license"), dict)
                else None,
                "starred_at": item.get("starred_at"),
            }
        )
    return records


def proposals(records: list[dict]) -> list[dict]:
    """Return unstar proposals by objective rules; nothing is executed."""
    out: list[dict] = []
    for r in records:
        reasons: list[str] = []
        action = "review"
        if r["archived"]:
            reasons.append(
                "R1 archived: repository is archived; confirm it is not a reference/classic"
            )
        if r["fork"]:
            reasons.append(
                "R2 fork: starred repo is a fork; the upstream project is the canonical star"
            )
            action = "recommend_unstar"
        if r["pushed_at"] and r["pushed_at"] < STALE_CUTOFF:
            reasons.append(
                f"R3 stale: no push since {r['pushed_at'][:10]} (over 2 years)"
            )
        if r["stars"] < 50 and r["created_at"] and r["created_at"] < "2025-01-01":
            reasons.append(
                f"R4 low-popularity: {r['stars']} stars and created {r['created_at'][:10]}"
            )
            action = "recommend_unstar"
        if reasons:
            out.append(
                {
                    "id": stable_id(r["full_name"]),
                    "full_name": r["full_name"],
                    "url": r["html_url"],
                    "stars": r["stars"],
                    "language": r["language"],
                    "pushed_at": r["pushed_at"],
                    "archived": r["archived"],
                    "fork": r["fork"],
                    "action": action,
                    "reasons": reasons,
                }
            )
    return sorted(
        out,
        key=lambda x: (x["action"] != "recommend_unstar", -x["stars"], x["full_name"]),
    )


def load_subjective(path: Path) -> dict:
    """Load manual review verdicts; validate every entry before use."""
    if not path.exists():
        return {"repos": [], "duplicate_groups": {}}
    data = json.loads(path.read_text(encoding="utf-8"))
    for d in data.get("repos", []):
        if d.get("verdict") not in VERDICTS:
            raise ValueError(
                f"bad verdict for {d.get('full_name')}: {d.get('verdict')!r}"
            )
        if not d.get("reason"):
            raise ValueError(f"missing reason for {d.get('full_name')}")
    return data


def apply_review(records: list[dict], flagged: list[dict], subjective: dict) -> dict:
    """Merge manual verdicts with objective rule flags; nothing is applied."""
    reviewed_at = subjective.get("reviewed_at")
    verdicts = {d["full_name"]: d for d in subjective.get("repos", [])}
    by_name = {r["full_name"]: r for r in records}
    proposed: list[dict] = []
    keep: list[dict] = []
    unresolved: list[dict] = []
    seen: set[str] = set()
    for x in flagged:
        d = verdicts.get(x["full_name"])
        item = dict(x)
        if d:
            seen.add(x["full_name"])
            item["verdict"] = d["verdict"]
            item["verdict_reason"] = d["reason"]
            item["reviewed_at"] = reviewed_at
            (keep if d["verdict"] == "keep" else proposed).append(item)
        else:
            unresolved.append(item)
    for name, d in verdicts.items():
        if name in seen:
            continue
        r = by_name.get(name)
        if r is None:
            raise ValueError(f"reviewed repo not in snapshot: {name}")
        item = {
            "full_name": name,
            "url": r.get("html_url") or r.get("url") or "",
            "stars": r["stars"],
            "language": r["language"],
            "pushed_at": r["pushed_at"],
            "archived": r["archived"],
            "fork": r["fork"],
            "category": r.get("category"),
            "verdict": d["verdict"],
            "verdict_reason": d["reason"],
            "reviewed_at": reviewed_at,
            "reasons": [],
        }
        (keep if d["verdict"] == "keep" else proposed).append(item)
    return {
        "proposed_unstar": sorted(
            proposed, key=lambda x: (-x["stars"], x["full_name"])
        ),
        "keep": sorted(keep, key=lambda x: (-x["stars"], x["full_name"])),
        "unresolved": sorted(
            unresolved,
            key=lambda x: (
                x["action"] != "recommend_unstar",
                -x["stars"],
                x["full_name"],
            ),
        ),
        "duplicate_groups": subjective.get("duplicate_groups", {}),
    }


def duplicate_name_groups(records: list[dict]) -> dict[str, list[str]]:
    groups: dict[str, list[dict]] = defaultdict(list)
    for r in records:
        name = r["full_name"].split("/")[-1].lower()
        groups[name].append(r)
    return {
        name: [x["full_name"] for x in sorted(rs, key=lambda x: -x["stars"])]
        for name, rs in sorted(groups.items())
        if len(rs) > 1
    }


def render_audit(
    records: list[dict], flagged: list[dict], dups: dict, merged: dict, subjective: dict
) -> str:
    by_cat: Counter[str] = Counter(r["category"] for r in records)
    by_lang = Counter(r["language"] or "unknown" for r in records)
    reviewed_at = subjective.get("reviewed_at", "not reviewed")
    lines = [
        "# GitHub Stars Audit",
        "",
        f"- Audited starred repos: **{len(records)}** (snapshot 2026-12-20)",
        f"- Categories used: **{len([c for c in CATEGORY_ORDER if by_cat.get(c)])}**",
        f"- Objective unstar candidates (`recommend_unstar`): **{sum(1 for x in flagged if x['action'] == 'recommend_unstar')}**",
        f"- Objective review candidates (`review`): **{sum(1 for x in flagged if x['action'] == 'review')}**",
        f"- Duplicate-name groups to inspect: **{len(dups)}**",
        f"- Manual review ({reviewed_at}): **{len(merged['proposed_unstar'])}** proposed unstar, "
        f"**{len(merged['keep'])}** kept, **{len(merged['unresolved'])}** unresolved",
        "",
        "> No GitHub state was changed. `unstar-proposal.json` / `.md` are proposals that",
        "> require owner approval; a backup of the full star list is exported before any",
        "> unstar command runs.",
        "",
        "## Categories",
        "",
        "| Category | Repos | Share |",
        "|---|---:|---:|",
    ]
    for cat in CATEGORY_ORDER:
        if by_cat.get(cat):
            lines.append(
                f"| `{cat}` | {by_cat[cat]} | {by_cat[cat] / len(records):.1%} |"
            )
    lines += [
        "",
        "Category folders: `audits/stars/categories/<category>.md` (one list per category).",
        "",
    ]
    lines += ["## Languages", "", "| Language | Repos |", "|---|---:|"]
    for lang, count in by_lang.most_common(20):
        lines.append(f"| {lang} | {count} |")
    lines += [
        "",
        "## Objective unstar rules",
        "",
        "- **R1 archived** — archived repo; confirm it is not a lasting classic/reference.",
        "- **R2 fork** — starred repo is a fork; star the upstream instead.",
        "- **R3 stale** — no push for more than 2 years; many high-star classic lists are fine to keep.",
        "- **R4 low popularity** — fewer than 50 stars and created before 2025; verify value or drop.",
        "- **R5 duplicate names** — same repo basename from different owners; inspect for replaced/superseded tools.",
        "",
        "Subjective duplicate/quality review (better alternative exists, obsolete tool, low value)",
        "lives in `subjective-review.json` and is merged into `unstar-proposal.json` / `.md`;",
        "nothing is unstarred before owner approval.",
        "",
        "## Status",
        "",
        "- Step 1 (this report): metadata audit and category folders, read-only — done 2026-12-20.",
        f"- Step 2: manual review recorded in `subjective-review.json` ({reviewed_at}) — done;",
        "  owner approval pending.",
        "- Step 3: backup star list, then unstar only the owner-approved manifest — pending owner approval.",
        "",
    ]
    return "\n".join(lines)


def render_proposal_md(merged: dict, subjective: dict) -> str:
    groups = merged["duplicate_groups"]
    lines = [
        "# GitHub Unstar Proposal (not applied)",
        "",
        "Generated from `sources/stars/starred.json` snapshot 2026-12-20 and manual review",
        f"`subjective-review.json` (reviewed {subjective.get('reviewed_at') or '-'}).",
        "Nothing has been unstarred. Review each item, edit or copy to an approved manifest,",
        "then run the unstar step only after owner approval.",
        "",
        f"- Proposed unstar: **{len(merged['proposed_unstar'])}**",
        f"- Kept after manual review: **{len(merged['keep'])}**",
        f"- Unresolved objective flags: **{len(merged['unresolved'])}**",
        "",
    ]
    for key, title in [
        ("proposed_unstar", "Proposed unstar"),
        ("keep", "Kept after manual review"),
        ("unresolved", "Unresolved objective flags"),
    ]:
        items = merged[key]
        lines += [f"## {title} ({len(items)})", ""]
        if not items:
            lines += ["_None._", ""]
            continue
        lines += [
            "| Repo | Stars | Language | Last push | Why |",
            "|---|---:|---|---|---|",
        ]
        for x in items:
            why = (x.get("verdict_reason") or "; ".join(x["reasons"])).replace("|", "/")
            lines.append(
                f"| [{x['full_name']}]({x['url']}) | {x['stars']} | {x['language'] or '-'} | "
                f"{x['pushed_at'][:10] or '-'} | {why} |"
            )
        lines.append("")
    lines += [f"## Duplicate-name groups reviewed ({len(groups)})", ""]
    if not groups:
        lines += ["_None._", ""]
        return "\n".join(lines)
    lines += ["| Group | Review |", "|---|---|"]
    for name, note in groups.items():
        lines.append(f"| `{name}` | {note.replace('|', '/')} |")
    lines.append("")
    return "\n".join(lines)


def render_category_md(cat: str, rows: list[dict]) -> str:
    lines = [
        f"# {cat}",
        "",
        f"Starred repositories classified as `{cat}` — {len(rows)} repos "
        "(snapshot 2026-12-20). Sorted by stars.",
        "",
        "| Repo | Stars | Language | Last push | Description |",
        "|---|---:|---|---|---|",
    ]
    for r in sorted(rows, key=lambda x: (-x["stars"], x["full_name"])):
        desc = (r["description"] or "").replace("|", "/")[:140]
        lines.append(
            f"| [{r['full_name']}]({r['html_url']}) | {r['stars']} | "
            f"{r['language'] or '-'} | {r['pushed_at'][:10] or '-'} | {desc} |"
        )
    lines.append("")
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input", type=Path, default=DEFAULT_INPUT)
    parser.add_argument("--out", type=Path, default=DEFAULT_OUT)
    parser.add_argument("--subjective", type=Path, default=None)
    args = parser.parse_args(argv)

    if not args.input.exists():
        print(f"ERROR: star JSON not found: {args.input}", file=sys.stderr)
        return 2
    records = load_starred(args.input)
    for r in records:
        r["category"] = classify_repo(r)
    flagged = proposals(records)
    dups = duplicate_name_groups(records)
    subjective = load_subjective(args.subjective or args.out / DEFAULT_SUBJECTIVE.name)
    merged = apply_review(records, flagged, subjective)

    args.out.mkdir(parents=True, exist_ok=True)
    categories_dir = args.out / "categories"
    categories_dir.mkdir(exist_ok=True)
    by_cat: dict[str, list[dict]] = defaultdict(list)
    for r in records:
        by_cat[r["category"]].append(r)
    for cat in CATEGORY_ORDER:
        if by_cat.get(cat):
            write_text(
                categories_dir / f"{cat}.md", render_category_md(cat, by_cat[cat])
            )

    write_json(
        args.out / "star-categories.json",
        {
            "snapshot": "2026-12-20",
            "count": len(records),
            "categories": {
                cat: [
                    {
                        "full_name": r["full_name"],
                        "url": r["html_url"],
                        "stars": r["stars"],
                        "language": r["language"],
                        "pushed_at": r["pushed_at"],
                        "description": r["description"],
                    }
                    for r in sorted(
                        by_cat[cat], key=lambda x: (-x["stars"], x["full_name"])
                    )
                ]
                for cat in CATEGORY_ORDER
                if by_cat.get(cat)
            },
            "duplicate_name_groups": dups,
        },
    )
    write_json(
        args.out / "unstar-proposal.json",
        {
            "snapshot": "2026-12-20",
            "approved": False,
            "reviewed_at": subjective.get("reviewed_at"),
            "proposed_unstar": merged["proposed_unstar"],
            "keep": merged["keep"],
            "unresolved": merged["unresolved"],
            "duplicate_groups": merged["duplicate_groups"],
        },
    )
    write_text(args.out / "unstar-proposal.md", render_proposal_md(merged, subjective))
    write_text(
        args.out / "STARS_AUDIT.md",
        render_audit(records, flagged, dups, merged, subjective),
    )
    print(
        f"Stars audited: {len(records)} | categories: {len(by_cat)} | "
        f"proposed unstar: {len(merged['proposed_unstar'])} | "
        f"kept: {len(merged['keep'])} | unresolved: {len(merged['unresolved'])}"
    )
    print("Category counts:", dict(Counter(r["category"] for r in records)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

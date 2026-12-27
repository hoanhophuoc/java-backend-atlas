# License policy

Allowed licenses for direct dependencies:

- Apache-2.0
- MIT
- BSD-2-Clause
- BSD-3-Clause
- EPL-2.0

Anything else (including GPL, AGPL, commercial, or unknown licenses) requires legal and
architecture approval before merge. Keep the license in the SBOM, preserve NOTICE files
where required, and re-scan on every dependency update. `DependencyPolicy` enforces the
allowlist in the lab tests.

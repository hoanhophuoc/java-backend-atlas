# Supply-chain pipeline policy

## Stages

1. **Verify:** pinned Gradle wrapper, Java 27 toolchain, unit tests, dependency insight.
2. **Image:** build the layered Spring Boot jar, build an OCI image, generate BuildKit SBOM and maximum provenance, and sign the image by digest.
3. **Verify and attest:** verify the signature with Cosign keyless signing and store a build-provenance attestation.
4. **Promote:** deploy only the immutable digest through a protected production environment; never promote a mutable tag.

## Rules

- Every third-party action is pinned to a full 40-character commit SHA.
- Cloud access uses GitHub OIDC and short-lived role credentials; long-lived AWS keys are forbidden.
- `permissions` starts with `contents: read` and widens only in the job that needs it.
- Release artifacts are verified before deployment: signature, identity, provenance, and SBOM.
- Image scanning at the registry or admission layer is a release gate for production; record the scanner, policy, and exception process beside the workflow.
- Rollback uses the previous signed digest; database migrations use expand-contract.
- Track change lead time, deployment frequency, failed deployment recovery time, change fail rate, and deployment rework rate.

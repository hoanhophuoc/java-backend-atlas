# ADR-001: Managed AWS services with narrow portability seams

## Status

Accepted.

## Context

The catalog API must ship quickly with PostgreSQL, queues, object storage, and least-privilege access. The team has
more AWS experience than multi-cloud operational experience. Mandating a vendor-neutral platform for every
component would add abstraction, cost, and failure modes without a current regulatory requirement.

## Decision

Use AWS managed services as the primary runtime: ECS Fargate or EKS for compute, RDS/Aurora PostgreSQL for data,
SQS for queues, S3 for objects, and Secrets Manager plus KMS for secrets. Keep portability at the application
boundary through Spring interfaces, domain ports, and AWS SDK v2 adapters: the catalog module does not import AWS
classes in its domain code. Avoid provider-specific features where an open standard is sufficient (for example,
PostgreSQL SQL, OCI images, OpenTelemetry export, and S3 API compatibility).

## Consequences

- Faster delivery and lower operations load through managed backups, patching, and scaling.
- Some lock-in remains in IAM, event routing, and managed database features; revisit if a multi-cloud or exit
  requirement appears.
- Package and deploy OCI images, keep configuration external, and use IaC so a move to another container platform or
  PostgreSQL host is an adapter and infrastructure change rather than a rewrite.
- Test the exit path for the database and object storage at least once per year.

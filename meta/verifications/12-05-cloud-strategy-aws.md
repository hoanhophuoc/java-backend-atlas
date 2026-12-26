---
chapter: 12.cloud-strategy-aws
verifier: independent researcher-web source check (fresh context)
date: 2026-12-26
result: pass
---

# Verification: Cloud Strategy and AWS for Java Backends

## Claims checked

| # | Claim | Source | Match? | Notes |
|---|---|---|---|---|
| 1 | AWS Well-Architected has six pillars: operational excellence, security, reliability, performance efficiency, cost optimization, sustainability | AWS Well-Architected Framework | yes | Confirmed |
| 2 | ECS on Fargate is serverless compute for containers; task definitions declare image, CPU, memory, and related runtime settings | Amazon ECS on AWS Fargate | yes | Confirmed |
| 3 | Amazon EKS is a managed Kubernetes service with a managed control plane | Amazon EKS User Guide | yes | Confirmed |
| 4 | AWS Lambda is event-driven managed compute; functions are short-lived and configured with memory, timeout, concurrency | AWS Lambda Developer Guide | yes | Confirmed; verifier notes 2026 docs use "Lambda Event Functions" naming |
| 5 | RDS Multi-AZ DB instance maintains a synchronous standby replica in another AZ with automatic failover, automated backups, and PITR | Amazon RDS User Guide | yes | Confirmed |
| 6 | Aurora is MySQL/PostgreSQL-compatible with distributed storage, read replicas, and Multi-AZ resilience | Amazon Aurora User Guide | yes | Confirmed |
| 7 | SQS standard queues provide at-least-once delivery and support a dead-letter queue | Amazon SQS Developer Guide | yes | Confirmed |
| 8 | EventBridge is a serverless event bus that routes events with rules and targets | Amazon EventBridge User Guide | yes | Confirmed; verifier notes current docs distinguish event-bus models |
| 9 | IAM best practices: least privilege, roles/temporary credentials instead of long-lived access keys, avoid wildcards, MFA for privileged users | AWS IAM Security Best Practices | yes | Confirmed |
| 10 | KMS manages encryption keys; Secrets Manager stores, retrieves, and rotates secrets; S3 supports Block Public Access and default encryption | AWS KMS, Secrets Manager, S3 docs | yes | Confirmed |
| 11 | VPC gateway endpoints serve S3 and DynamoDB; interface endpoints use elastic network interfaces | AWS PrivateLink and VPC Endpoints | yes | Confirmed |
| 12 | AWS SDK for Java 2.x provides `SqsClient` and builders; Maven Central SQS latest release is 2.61.7 | AWS SDK for Java 2.x Developer Guide; Maven metadata | yes | Confirmed; metadata latest/release 2.61.7 |

## Version-specific checks

- [x] Pinned versions match `sources/registry/versions.yaml`: AWS SDK SQS 2.61.7, PostgreSQL 19.0, Java 27, Spring Boot 4.2.1.
- [x] Lab does not claim Spring Cloud AWS compatibility with Boot 4.2.1; it uses AWS SDK v2 concepts directly.
- [x] No AWS resources are created by the lab.

## Code checks

- [x] `delivery/aws/` artifacts match the chapter's architecture, IAM policy, cost model, and portability ADR.
- [x] `cd code/java-build-delivery && ./gradlew --no-daemon test build` — 40 tests, 0 failures.
- [x] `AwsArtifactsTest` (4 tests) validates architecture coverage, policy validity/least-privilege audit, cost model content, and ADR sections.
- [x] `AwsLogicTest` (4 tests) validates advisor choices, IAM wildcard/NotAction findings, cost model math, and ADR validation.

## Findings

1. [minor, noted] The verifier suggested precision notes for 2026 AWS naming: Lambda "Event Functions", RDS Multi-AZ DB instance vs Multi-AZ DB cluster, Aurora multi-AZ terminology, and EventBridge event-bus models. The chapter's core claims are accurate; these are optional wording refinements.
2. [minor, noted] Verifier had web access only and could not read local files or confirm cited URL HTTP status; a local URL check found all chapter/packet URLs return 200.
3. [minor, noted] Maven metadata is a moving latest value; chapter pins 2.61.7 as verified at 2026-12-26.

## Verdict

pass — all claim groups match primary AWS documentation and Maven Central metadata. Chapter is verified with `verified_at: 2026-12-26`.

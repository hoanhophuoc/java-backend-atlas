---
id: 12.cloud-strategy-aws
title: Cloud Strategy and AWS for Java Backends
part: 12-build-delivery
chapter: 5
level: senior
status: outline
verified_at: null
versions:
  java: '27'
  spring-boot: 4.2.1
sources: []
prerequisites: []
related: []
tags:
- cloud
- aws
---

# Cloud Strategy and AWS for Java Backends

> **Status:** outline — structure only, no verified claims yet.
> Author this chapter via `meta/authoring-protocol.md` (research packet → draft → independent verification).

## 1. Why it matters / mental model

- **Why it matters:** cloud choices determine cost, resilience, security, and lock-in; lifting-and-shifting without cloud-native design wastes money and misses reliability benefits.
- **Mental model:** workload → compute/network/storage/data/managed services → operational & cost model → reliability/security boundaries → migration/exit strategy.
- **Learning outcomes:** choose AWS compute/data/messaging services; design HA/network/security; estimate and control cost; plan migration/portability.
- **Prerequisites / artifact:** Docker/K8s/CI, distributed basics; lab with AWS architecture diagram, IaC sketch, cost/HA trade-offs, and a decision record (no real cloud spend required).

## 2. How it works (deep dive)

- Compute: EC2 vs ECS/Fargate vs EKS vs Lambda vs App Runner/Elastic Beanstalk; control vs ops vs cold starts; autoscaling/spot/reserved. `code/java-spring-boot-4-2` reference if relevant.
- Data/storage: RDS/Aurora vs self-managed PostgreSQL on EC2, DynamoDB vs RDS, S3, EBS/EFS; backups/PITR/multi-AZ; connection pooling (RDS Proxy/PgBouncer) and serverless DB caveats.
- Messaging/integration: SQS/SNS/EventBridge/Kinesis/MSK vs self-managed Kafka; API Gateway/ALB/NLB; service discovery; Lambda integration limits.
- Networking/security: VPC/subnets/SGs/NACLs/NAT/endpoints, IAM roles/policies/OIDC, KMS/Secrets Manager, WAF/Shield, TLS/ACM, private vs public exposure.
- Reliability: multi-AZ/multi-region, health checks/auto-scaling, backups/DR/RTO/RPO, chaos/failover, quotas/throttling.
- Cost modelling: pricing dimensions (compute/storage/transfer/requests/NAT/logs), right-sizing, spot/savings plans, observability cost, tagging/budgets/alarms; total cost including ops.
- Operations: IaC (CDK/CloudFormation/Terraform/OpenTofu), CI/CD/OIDC, observability (CloudWatch/X-Ray/OTel), runbooks, patching/managed services.
- Portability/strategy: lock-in vs managed benefits, abstraction seams (Spring Cloud AWS/ports/adapters), migration waves/replatform/refactor, exit/DR plan.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

- **Version-pinned setup:** Boot 4.2.1, Spring Cloud AWS (version verified), AWS SDK v2 SQS/SNS/S3/KMS, PostgreSQL 19 RDS/Aurora option; IaC tool pinned (CDK/Terraform verified).
- **Guided labs:** architecture diagram for Boot API + PostgreSQL + SQS + S3 + ECS/EKS/Lambda option; IAM least-privilege policy sketch; cost estimate/trade-off table; portability ADR.
- **Best practices:** managed services where sensible; least privilege/OIDC; private networking/secrets manager; tagging/budgets; backups/DR; avoid per-request NAT/data-transfer traps.
- **Code module (planned):** `code/java-cloud-aws/` — not written (architecture/IaC artifact).

## 4. Latest capabilities in the pinned version (current APIs only)

- Current AWS Java SDK v2 and Spring Cloud AWS releases compatible with Spring Boot 4.2.1.
- Deployment options, managed services, cost, and resilience trade-offs.

## 5. Alternatives and trade-offs

- **EC2 vs ECS/EKS vs Lambda:** EC2 gives control and lift-and-shift fit; containers give flexible scaling/ecosystem; Lambda is event-driven/serverless but cold starts/time limits/cost profile.
- **Managed RDS/Aurora vs self-managed DB:** managed reduces ops/backups/HA but costs/licensing/feature lag; self-managed gives control at high ops burden.
- **SQS/SNS/EventBridge vs Kafka/MSK:** managed queues are simple/ops-light; Kafka gives replay/streaming/ecosystem but ops/cost.
- **AWS-native vs portable abstraction:** native gives best integration; portable reduces lock-in but may lose features.
- **Single-cloud vs multi-cloud:** multi-cloud can address regulation/negotiation but multiplies complexity/skills; start single-cloud well-architected.

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Containerized Boot API | ECS Fargate/EKS + ALB + managed DB | Unmanaged HA/backups by hand |
| Event/queue workloads | SQS/SNS/EventBridge + DLQ | Self-managed broker without ops team |
| Static assets/uploads | S3 + CDN + least-privilege IAM | Serving files from app disk only |
| Sensitive config | Secrets Manager/KMS + IAM role | Secrets in env files/user data |
| Cost control | Budgets/tags/right-size/spot/savings | Untagged resources/NAT-heavy design |

## 7. Production checklist

- [ ] Architecture covers HA/DR/RTO/RPO and service limits/quotas.
- [ ] IAM least privilege/OIDC; network segmentation/private endpoints; encryption at rest/in transit.
- [ ] Backups/PITR/failover tested; monitoring/alerting/runbooks tied to SLOs.
- [ ] Cost tags/budgets/alarms/right-sizing reviewed; data-transfer/NAT costs considered.
- [ ] IaC reproducible; portability/exit plan documented.

## 8. Pitfalls

1. **Lift-and-shift without cloud design** — no HA/cost benefits; re-architect for managed/scaling where it pays.
2. **Overprivileged IAM/long-lived keys** — security blast radius; roles/OIDC/least privilege.
3. **Ignoring data-transfer/NAT/log costs** — surprise bills; cost model/tagging/budgets.
4. **Single-AZ/no backups tested** — data loss/outage; multi-AZ/PITR/drills.
5. **Serverless DB connection storms** — exhaustion/throttling; pooling/proxy or container compute.

## 9. Verified example

Path: `code/` — not written yet.

- **Planned artifact:** reference architecture diagram, IAM policy sketch, IaC sample, cost/trade-off table, portability ADR; optional LocalStack integration test.
- **Evidence required at verification:** artifacts reviewed against official AWS/Spring docs, IaC syntax check/plan, and explicit no-real-spend note.

## 10. Self-check

1. When would you choose ECS/Fargate vs EKS vs Lambda for a Spring Boot service?
2. Which AWS services provide queues, events, and streaming?
3. How do IAM roles/OIDC improve CI and workload security?
4. Which cost drivers most often surprise backend teams?

## 11. Sources

- **Target official sources:** AWS Well-Architected Framework/service docs (ECS/EKS/Lambda/RDS/Aurora/SQS/SNS/EventBridge/S3/IAM/KMS), Spring Cloud AWS docs, AWS SDK v2 docs, Boot 4.2.1 docs.
- **Volume books:** Cloud Native Spring in Action; AWS Well-Architected/cloud architecture references; Designing Data-Intensive Applications.
- **Packet plan:** create `sources/excerpts/12-cloud-strategy-aws.md` with official excerpts and book locators.

## 12. Changelog

- 2026-12-17: created (outline).
- 2026-12-22: detailed chapter-specific outline added (plan only, no verified claims).
- 2026-12-23: migrated outline to Java 27 / Spring Boot 4.2.1 latest-only coverage.

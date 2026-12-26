# AWS reference architecture for a Spring Boot catalog API

## Workload

A stateless Spring Boot 4.2.1 catalog API on Java 27 with a PostgreSQL 19 database, asynchronous order events, and
private object storage for imported catalog assets. No AWS resources are created by this lab; the document and
policy are reviewed as artifacts.

## Architecture

```text
Client -> Route 53 -> CloudFront / ALB -> ECS Fargate service (catalog-api, 3+ tasks)
                                             |  \
                                             |   -> SQS standard queue + DLQ -> worker service
                                             |   -> S3 private bucket (catalog assets)
                                             -> RDS for PostgreSQL Multi-AZ (or Aurora PostgreSQL)
```

- **Compute:** Amazon ECS on Fargate is the default for a containerized Spring Boot API: AWS manages hosts, the task
  definition pins the signed image digest, and service auto scaling adjusts task count from CPU or request metrics.
- **Kubernetes option:** Amazon EKS when the platform needs the Kubernetes API, Helm/Kustomize, or a multi-tenant
  cluster; the Kubernetes lab manifests in `delivery/kubernetes/` apply.
- **Serverless option:** AWS Lambda for event handlers and bursty, short-lived work; keep long-running JVM APIs on
  containers to avoid per-invocation cold starts and timeout limits.
- **Database:** Amazon RDS for PostgreSQL with Multi-AZ for automatic failover and automated backups; Aurora
  PostgreSQL when higher throughput and a growing distributed storage layer justify the cost. Use RDS Proxy or a
  connection pool for bursty clients and Lambda.
- **Messaging:** SQS standard queues with a dead-letter queue for at-least-once event delivery; EventBridge for
  routing events from many producers to many consumers; MSK only when replayable streams are required.
- **Storage:** S3 general-purpose buckets are private by default; use IAM and bucket policies, block public access,
  and encryption with KMS.

## Reliability and security

- Multi-AZ by default; multi-Region only when the RTO/RPO and cost justify it. Test backups, restores, and failover.
- Private subnets for tasks, database, and endpoints; VPC endpoints for S3, SQS, Secrets Manager, and KMS to avoid
  NAT data-processing charges.
- IAM roles for tasks and GitHub OIDC for CI; no long-lived access keys. Secrets live in Secrets Manager and are
  encrypted with KMS.
- Use a tag strategy (`application`, `environment`, `owner`, `cost-center`), AWS Budgets alarms, and right-sizing
  reviews. Include data transfer, NAT gateway, and log ingestion in the cost model.
- Infrastructure is defined with an IaC tool (AWS CDK, CloudFormation, or Terraform), reviewed like code, and
  deployed through the pipeline in `delivery/pipeline/ci.yml`.

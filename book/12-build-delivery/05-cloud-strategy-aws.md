---
id: 12.cloud-strategy-aws
title: Cloud Strategy and AWS for Java Backends
part: 12-build-delivery
chapter: 5
level: senior
status: verified
verified_at: "2026-12-26"
versions:
  java: "27"
  spring-boot: "4.2.1"
  aws-sdk-sqs: "2.61.7"
  postgresql: "19.0"
sources:
  - id: aws-well-architected
    type: official
    locator: "AWS Well-Architected Framework"
    url: "https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html"
  - id: aws-ecs-fargate
    type: official
    locator: "Amazon ECS on AWS Fargate"
    url: "https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html"
  - id: aws-eks
    type: official
    locator: "Amazon EKS User Guide"
    url: "https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html"
  - id: aws-lambda
    type: official
    locator: "AWS Lambda Developer Guide"
    url: "https://docs.aws.amazon.com/lambda/latest/dg/welcome.html"
  - id: aws-rds
    type: official
    locator: "Amazon RDS User Guide"
    url: "https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html"
  - id: aws-aurora
    type: official
    locator: "Amazon Aurora User Guide"
    url: "https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/CHAP_AuroraOverview.html"
  - id: aws-sqs
    type: official
    locator: "Amazon SQS Developer Guide"
    url: "https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html"
  - id: aws-eventbridge
    type: official
    locator: "Amazon EventBridge User Guide"
    url: "https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html"
  - id: aws-iam-best-practices
    type: official
    locator: "AWS IAM Security Best Practices"
    url: "https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html"
  - id: aws-kms
    type: official
    locator: "AWS KMS Developer Guide"
    url: "https://docs.aws.amazon.com/kms/latest/developerguide/overview.html"
  - id: aws-secrets-manager
    type: official
    locator: "AWS Secrets Manager User Guide"
    url: "https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html"
  - id: aws-s3
    type: official
    locator: "Amazon S3 User Guide"
    url: "https://docs.aws.amazon.com/AmazonS3/latest/userguide/Welcome.html"
  - id: aws-vpc-endpoints
    type: official
    locator: "AWS PrivateLink and VPC Endpoints"
    url: "https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html"
  - id: aws-sdk-java-v2
    type: official
    locator: "AWS SDK for Java 2.x Developer Guide"
    url: "https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html"
  - id: aws-sdk-sqs-metadata
    type: official
    locator: "Maven Central: AWS SDK for Java v2 SQS metadata"
    url: "https://repo1.maven.org/maven2/software/amazon/awssdk/sqs/maven-metadata.xml"
  - id: packet-12-cloud-strategy-aws
    type: internal
    locator: "sources/excerpts/12-cloud-strategy-aws.md"
prerequisites:
  - 12.docker-for-java
  - 12.ci-cd-and-supply-chain
related:
  - 12.kubernetes-for-backend
  - 12.graalvm-native-images
tags:
  - cloud
  - aws
  - architecture
  - cost
  - portability
---

# Cloud Strategy and AWS for Java Backends

> **TL;DR.** Choose the simplest AWS compute service that matches the workload shape: ECS on Fargate for a containerized Spring Boot API, EKS when the platform needs the Kubernetes API, Lambda for event-driven short-lived work, and EC2 for specialized compute [Amazon ECS on AWS Fargate](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html), [Amazon EKS User Guide](https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html), [AWS Lambda Developer Guide](https://docs.aws.amazon.com/lambda/latest/dg/welcome.html). Put state in managed PostgreSQL (RDS or Aurora), use SQS and EventBridge for asynchronous flows, authenticate workloads with IAM roles and OIDC, keep secrets in Secrets Manager with KMS, and review the design against the six Well-Architected pillars and a real cost model [AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html).

## 1. Why it matters / mental model

Cloud architecture is a set of trade-offs, not a checklist of services. The same Spring Boot service can run on ECS Fargate, EKS, Lambda, or EC2; each choice changes cost, operational load, scaling behavior, networking, and lock-in. A lift-and-shift design on virtual machines misses managed backups, failover, elasticity, and least-privilege workload identities. A serverless design for every workload can introduce cold starts, connection storms, timeout limits, and a surprising bill. A well-architected design starts from the workload and measures.

Mental model:

1. **Workload shape:** request/response API, event consumer, scheduled job, streaming pipeline, or batch job; latency, duration, throughput, and state determine compute.
2. **Data and messaging:** relational transactions in RDS or Aurora; asynchronous work in SQS; routing and integration in EventBridge; objects in S3.
3. **Network and identity:** private subnets, security groups, VPC endpoints, IAM roles, OIDC, KMS, and Secrets Manager define who can reach what.
4. **Reliability:** Multi-AZ, backups, restore drills, quotas, and SLOs define how the system behaves when a component fails.
5. **Cost and operations:** pricing dimensions, tagging, budget alarms, right-sizing, and IaC reviews make cost and change visible.
6. **Portability:** keep domain code independent of AWS APIs through ports and adapters, and document where managed-service lock-in is accepted [Portability ADR].

Learning outcomes:

- choose AWS compute for a Spring Boot workload and justify the choice;
- design managed data, queueing, and event routing with failure handling;
- apply least-privilege IAM, OIDC, KMS, Secrets Manager, S3, and VPC endpoint controls;
- build a cost model that includes NAT, data transfer, logs, and operations;
- review reliability and portability trade-offs and record an ADR.

## 2. How it works (deep dive)

### Well-Architected pillars

The AWS Well-Architected Framework organizes architecture review around six pillars: operational excellence, security, reliability, performance efficiency, cost optimization, and sustainability [AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html). Use the pillars as review questions rather than a scorecard:

- **Operational excellence:** who deploys, how rollback works, what runbooks and dashboards exist, how infrastructure changes are reviewed?
- **Security:** least privilege, encryption, secret rotation, network boundaries, audit logs, and supply-chain integrity.
- **Reliability:** Multi-AZ, backup/restore, quotas, health checks, graceful degradation, and tested failover.
- **Performance efficiency:** right instance/task size, connection pooling, caching, asynchronous offload, and load tests.
- **Cost optimization:** usage-based sizing, storage lifecycle, data-transfer paths, and unit economics.
- **Sustainability:** right-sizing, efficient Graviton/ARM options where compatible, and avoiding idle capacity.

### Compute options

**Amazon ECS on Fargate** is serverless compute for containers on Amazon ECS. Tasks run without managing EC2 instances; a task definition declares the container image, CPU, memory, ports, and environment [Amazon ECS on AWS Fargate](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html). For a stateless Spring Boot API, Fargate is often the shortest path: package the same OCI image, register a task definition with CPU/memory, run a service behind an Application Load Balancer, and configure service auto scaling. You manage the application and task definition; AWS manages hosts and scheduling.

**Amazon EKS** is a managed Kubernetes service that runs the Kubernetes control plane and integrates with AWS networking, IAM, and observability [Amazon EKS User Guide](https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html). Choose EKS when the platform already needs the Kubernetes API, Helm/Kustomize, operators, or a multi-team cluster; otherwise ECS can be simpler. The Kubernetes chapter's manifests apply directly: Deployment, Service, probes, PDB, HPA, NetworkPolicy, and restricted Pod Security. EKS adds cluster-level concerns: control-plane version upgrades, add-ons, node groups or Fargate profiles, ingress controller, metrics server, and pod identity.

**AWS Lambda** runs code in response to events and manages the compute fleet; invocations are short-lived, with configurable memory, timeout, and concurrency [AWS Lambda Developer Guide](https://docs.aws.amazon.com/lambda/latest/dg/welcome.html). Lambda fits event handlers, webhook consumers, scheduled jobs, and bursty, short-lived work. A long-running Spring Boot API usually stays on containers: JVM cold starts, per-invocation lifecycle, timeout limits, and database connection behavior are a poor fit for request-heavy always-on services. When using Lambda with a relational database, use connection pooling/proxy or limit concurrency to avoid connection storms.

**Amazon EC2** gives full control over virtual machines. Use it for specialized compute, GPU workloads, software with kernel or licensing constraints, or a short-term migration path. EC2 shifts patching, scaling, and availability design to the team; do not choose it just because the application already runs on a VM.

### Data: RDS and Aurora PostgreSQL

Amazon RDS is a managed relational database service with automated backups, point-in-time recovery, and Multi-AZ deployments that maintain a synchronous standby replica for failover [Amazon RDS User Guide](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html). For a Spring Boot service with transactional catalog data, RDS for PostgreSQL with Multi-AZ is a strong default. The application uses a primary endpoint; failover moves the database to the standby in another Availability Zone. Backups and PITR cover logical and accidental data loss; test restore to a separate instance and record the RTO/RPO.

Amazon Aurora is MySQL- and PostgreSQL-compatible with a distributed storage layer, read replicas, backup/restore, and Multi-AZ resilience [Amazon Aurora User Guide](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/CHAP_AuroraOverview.html). Aurora fits higher throughput, read-heavy workloads, and teams that benefit from fast failover and storage scaling. It costs more per instance-hour and has I/O and storage pricing dimensions; compare total cost against RDS before choosing it. The book pins PostgreSQL 19 as the target relational version; managed RDS/Aurora engine availability for a specific major version must be checked at deployment time rather than assumed.

Connection management matters. A JVM service uses a bounded connection pool sized to the database max connections. Lambda concurrency multiplies connections quickly; use a proxy/pooler or reserve concurrency. Enable encryption at rest with KMS and enforce TLS in transit. Run schema migrations as a controlled job with expand-contract, not from every application instance at startup.

### Messaging: SQS and EventBridge

Amazon SQS is a fully managed message queue service. Standard queues provide at-least-once delivery, so consumers must be idempotent; a dead-letter queue captures messages that fail repeated processing [Amazon SQS Developer Guide](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html). The lab architecture uses an SQS standard queue plus DLQ for catalog order events and a worker service consuming them. Configure visibility timeout, retention, redrive policy, and alarms on queue depth and DLQ size.

Amazon EventBridge is a serverless event bus that routes events from producers to targets using rules and event patterns [Amazon EventBridge User Guide](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html). Use EventBridge when many producers publish events and many consumers subscribe with filtering and routing; use SQS when a single consumer group needs buffered work with retries and a DLQ. Both approaches require event schemas and idempotency keys; duplicate delivery is normal, not an exception.

### Networking, identity, secrets, and storage

**Network:** run tasks, databases, and endpoints in private subnets. VPC endpoints provide private connectivity to supported AWS services: gateway endpoints serve S3 and DynamoDB, and interface endpoints use elastic network interfaces in subnets [AWS PrivateLink and VPC Endpoints](https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html). Endpoints can reduce NAT gateway data-processing charges and keep traffic off the public internet; they add hourly and data charges for interface endpoints, so model the crossover.

**IAM:** grant least privilege, use IAM roles and temporary credentials instead of long-lived access keys, avoid wildcard permissions, and use MFA for privileged users [AWS IAM Security Best Practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html). An ECS task role scopes permissions for the service; EKS Pod Identity or service-account roles scope Pod permissions; Lambda uses an execution role; GitHub OIDC provides short-lived CI credentials. Separate roles by workload and environment, and condition access on region and resource ARNs where useful.

**Secrets and encryption:** AWS KMS creates and manages encryption keys, and integrated services use KMS keys for encryption at rest [AWS KMS Developer Guide](https://docs.aws.amazon.com/kms/latest/developerguide/overview.html). AWS Secrets Manager stores, retrieves, and rotates secrets such as database credentials through IAM-controlled API calls [AWS Secrets Manager User Guide](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html). The application gets a task role with `secretsmanager:GetSecretValue` scoped to the named secret; it does not embed credentials in environment files or images.

**Object storage:** Amazon S3 is object storage; S3 Block Public Access and bucket policies restrict public exposure, and default encryption protects objects at rest [Amazon S3 User Guide](https://docs.aws.amazon.com/AmazonS3/latest/userguide/Welcome.html). Keep buckets private, grant the application only the object actions it needs on the required prefix, and use lifecycle rules for cost and retention.

### Reliability and disaster recovery

Reliability starts with the SLO and the failure modes. Multi-AZ covers an Availability Zone failure for stateless compute and RDS Multi-AZ/Aurora; it does not cover a Region failure or accidental deletion. Define RTO and RPO per data class, then choose backups, point-in-time recovery, cross-Region replication, and restore drills to meet them. Test restoring a database backup into an isolated environment and measure how long it takes.

Set service quotas and alarms before load. Autoscaling policies need headroom and scale-in stabilization. Queue consumers need idempotency and DLQs. Downstream failures need timeouts, retries with backoff, circuit breakers, and degraded responses. A cloud architecture that assumes dependencies never fail is not reliable.

### Cost model and operations

Cost is a first-class design constraint. Model each line as `usage x unit price` using the AWS Pricing Calculator or Price List API at review time; do not hard-code prices in architecture documents because they change by Region, commitment, and architecture [Cost model]. Include:

- compute hours and right-sizing;
- database instance hours, storage, backup, I/O;
- SQS requests and payload size;
- S3 storage, requests, retrieval, lifecycle transition;
- data transfer, internet egress, cross-AZ traffic;
- NAT gateway hours and processed data;
- observability ingestion, retention, and traces;
- CI/CD minutes, registry storage, artifact retention;
- operations labor and migration effort.

Tag every resource with `application`, `environment`, `owner`, and `cost-center`; set budget alarms and anomaly detection before production traffic. Review unit cost per request or tenant, not only the total invoice. Use Savings Plans or Reserved Instances only after the baseline is stable; keep variable load on Spot or Fargate where interruption tolerance allows.

Infrastructure as code (Terraform, AWS CDK, or CloudFormation) makes architecture reviewable, repeatable, and auditable. The lab does not create AWS resources; it provides the architecture, IAM policy, cost model, and decision record that an IaC implementation would realize.

### Portability and AWS SDK for Java 2.x

Portability is a business decision, not a binary. AWS managed services reduce operational load but create lock-in in IAM, event routing, and managed database features. Keep domain code and use-case logic free of AWS imports; place AWS SDK calls behind ports and adapters. Use open formats and standards where they are sufficient: PostgreSQL SQL, OCI images, OpenTelemetry, and S3 API compatibility. Write an ADR that states which lock-in is accepted and what the exit path is.

The AWS SDK for Java 2.x provides service clients such as `SqsClient`, synchronous and asynchronous APIs, builders for region and credentials, and the default credential provider chain [AWS SDK for Java 2.x Developer Guide](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html). At verification, Maven Central reports SQS SDK 2.61.7 [Maven Central: AWS SDK for Java v2 SQS metadata](https://repo1.maven.org/maven2/software/amazon/awssdk/sqs/maven-metadata.xml). Prefer the SDK directly behind an adapter over adding a framework integration whose compatibility with Spring Boot 4.2.1 is not yet proven. Build clients once, reuse them, set timeouts/retries, and inject credentials from the runtime role rather than static configuration.

## 3. Modern usage (java 27 / spring-boot 4.2.1)

The lab artifacts are in `code/java-build-delivery/delivery/aws/`:

- `architecture.md`: reference architecture for the Spring Boot 4.2.1 catalog API with ECS Fargate as default, EKS/Lambda options, RDS/Aurora PostgreSQL, SQS + DLQ, EventBridge, S3, KMS, Secrets Manager, VPC endpoints, multi-AZ, security, and cost review.
- `iam-policy.json`: scoped policy with `sqs:SendMessage` on the catalog events queue, `s3:GetObject` on the catalog assets prefix, and `secretsmanager:GetSecretValue` on the catalog database secret with a region condition.
- `cost-model.md`: cost lines, formula, and guardrails (`usage x unit price`, tagging, budgets, unit economics).
- `portability-adr.md`: ADR-001 accepting managed AWS services with ports/adapters, PostgreSQL, OCI, OpenTelemetry, and S3 compatibility as exit seams.

The lab's Java logic encodes the decision rules:

```java
// AwsComputeAdvisor.java (excerpt)
public static AwsCompute recommend(WorkloadProfile profile) {
    if (profile.needsKubernetesApi()) {
        return AwsCompute.EKS;
    }
    if (profile.eventDriven() && !profile.longRunning() && !profile.highThroughputJvm()) {
        return AwsCompute.LAMBDA;
    }
    if (profile.needsSpecializedCompute()) {
        return AwsCompute.EC2;
    }
    return AwsCompute.ECS_FARGATE;
}
```

`AwsComputeAdvisor` is a teaching model, not an AWS API. The sample IAM policy is validated by `IamPolicyAudit`; a real deployment should generate policies from IaC and review them with IAM Access Analyzer. The lab intentionally creates no AWS resources and makes no cloud spend.

## 4. Latest capabilities in the pinned version (current APIs only)

| Capability | Current service / API | What it provides |
|---|---|---|
| Serverless containers | ECS on Fargate | Run OCI tasks without managing EC2 hosts [Amazon ECS on AWS Fargate](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html) |
| Managed Kubernetes | Amazon EKS | Managed Kubernetes control plane with AWS networking and IAM integration [Amazon EKS User Guide](https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html) |
| Event-driven compute | AWS Lambda | Managed event-response functions with configurable memory, timeout, and concurrency [AWS Lambda Developer Guide](https://docs.aws.amazon.com/lambda/latest/dg/welcome.html) |
| Managed PostgreSQL | RDS for PostgreSQL Multi-AZ | Managed backups, PITR, synchronous standby failover [Amazon RDS User Guide](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html) |
| High-throughput PostgreSQL | Amazon Aurora PostgreSQL-compatible | Distributed storage, read replicas, Multi-AZ [Amazon Aurora User Guide](https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/CHAP_AuroraOverview.html) |
| Queues | Amazon SQS standard + DLQ | Managed at-least-once queue with dead-letter handling [Amazon SQS Developer Guide](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html) |
| Event bus | Amazon EventBridge | Rule-based routing between producers and targets [Amazon EventBridge User Guide](https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html) |
| Workload identity | IAM roles, GitHub OIDC, ECS/EKS/Lambda roles | Short-lived credentials and least-privilege policies [AWS IAM Security Best Practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html) |
| Encryption and secrets | AWS KMS, Secrets Manager | Managed keys, secret storage, and rotation [AWS KMS Developer Guide](https://docs.aws.amazon.com/kms/latest/developerguide/overview.html), [AWS Secrets Manager User Guide](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html) |
| Private connectivity | VPC gateway and interface endpoints | Private access to AWS services without NAT/public internet [AWS PrivateLink and VPC Endpoints](https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html) |
| Java SDK | AWS SDK for Java 2.x, SQS 2.61.7 | Typed service clients, builders, credential chain [AWS SDK for Java 2.x Developer Guide](https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html) |

## 5. Alternatives and trade-offs

| Choice | Strengths | Costs / trade-offs |
|---|---|---|
| ECS Fargate vs EKS vs Lambda vs EC2 | Fargate is simple serverless containers; EKS offers Kubernetes ecosystem; Lambda is event-driven and ops-light; EC2 gives full control | EKS adds cluster operations; Lambda has short invocation limits and cold starts; EC2 shifts patching and scaling to the team |
| RDS vs Aurora | RDS is simple, predictable, and PostgreSQL-native; Aurora scales storage and read replicas | Aurora costs more and adds I/O/storage pricing; RDS scaling and failover time may be enough |
| SQS vs EventBridge vs Kafka/MSK | SQS is simple queued work; EventBridge routes many events; Kafka/MSK offers replay and streaming | Kafka/MSK needs broker operations and capacity planning; SQS/EventBridge require idempotent consumers and schema discipline |
| Managed services vs self-managed on EC2 | Managed reduces operations and adds backups/HA/rotation | Lock-in, cost, and feature constraints; self-managed gives control at high operational cost |
| Single-cloud vs multi-cloud | Single-cloud uses native services efficiently and keeps skills focused | Multi-cloud can satisfy regulatory or negotiation needs but multiplies cost, tooling, and skills; abstract at domain boundaries first |
| AWS-native vs portable abstraction | Native integration is simpler and more capable | Abstraction can hide useful features and slow delivery; choose seams where exit is plausible [Portability ADR] |
| VPC endpoints vs NAT gateway | Endpoints keep service traffic private and can reduce NAT data charges | Interface endpoints have hourly and data charges; gateway endpoints cover S3/DynamoDB only |

## 6. Decision guide

| Situation | Prefer | Avoid / note |
|---|---|---|
| Stateless containerized Spring Boot API | ECS Fargate + ALB + RDS PostgreSQL Multi-AZ | Managing EC2 hosts without a specialized need |
| Platform needs Kubernetes API or operators | Amazon EKS with the Kubernetes chapter's manifests | EKS solely because Kubernetes is familiar |
| Event handler, webhook, scheduled work | Lambda with concurrency limits and connection management | Long-running request APIs on Lambda |
| Transactional relational data | RDS for PostgreSQL with Multi-AZ, backups, PITR, restore drills | Single-AZ database without tested backups |
| Higher throughput/read scaling | Aurora PostgreSQL after a cost comparison | Assuming Aurora is always cheaper than RDS |
| Asynchronous work queue | SQS standard + DLQ + idempotent consumer | Queue without DLQ, visibility timeout, or alerting |
| Routing events from many producers | EventBridge rules and schemas | Point-to-point integrations that multiply with every consumer |
| Sensitive configuration | Secrets Manager + KMS + workload role | Secrets in environment files or images |
| Cost review | Modeled lines, tags, budget alarms, unit cost | Optimizing only the EC2/container invoice |
| Portability requirement | Domain ports/adapters, PostgreSQL, OCI, OpenTelemetry, ADR | Pretending every managed feature is portable |

## 7. Production checklist

- [ ] Workload profile and compute choice are documented; ECS/EKS/Lambda/EC2 choice is justified.
- [ ] Multi-AZ, backups, PITR, restore drill, RTO/RPO, and quotas are defined.
- [ ] Database schema migrations follow expand-contract and run as a controlled job.
- [ ] Queue/event consumers are idempotent with retries, DLQ, and alarms.
- [ ] Private subnets, security groups, VPC endpoints, and least-privilege IAM roles are reviewed.
- [ ] CI uses GitHub OIDC; workloads use task/execution roles; no long-lived access keys.
- [ ] Secrets are in Secrets Manager with KMS encryption and rotation; S3 buckets block public access.
- [ ] Cost model covers compute, database, data transfer, NAT, storage, logs, and operations; tags and budget alarms exist.
- [ ] Infrastructure is defined as code and reviewed; no manual console drift.
- [ ] Architecture is reviewed against all six Well-Architected pillars and recorded with a portability ADR.

## 8. Pitfalls

1. **Choosing compute by habit.** Lifting a VM-based service to EC2 keeps patching and scaling burden; compare Fargate, EKS, and Lambda against the workload profile.
2. **Single-AZ database without restore drills.** A backup that has never been restored is a hope; use Multi-AZ, PITR, and periodic restore tests [Amazon RDS User Guide](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html).
3. **Serverless database connection storms.** Lambda concurrency multiplies connections and exhausts RDS; pool connections or reserve concurrency.
4. **Overprivileged IAM or long-lived keys.** Wildcards and static keys increase blast radius; use scoped roles and short-lived OIDC credentials [AWS IAM Security Best Practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html).
5. **Ignoring NAT and data-transfer costs.** NAT gateway processing, cross-AZ chatter, and log ingestion can exceed compute cost; model them and use VPC endpoints where justified [Cost model].
6. **SQS message without idempotency or DLQ.** At-least-once delivery means duplicates happen; consumers must tolerate retries and failures must land somewhere visible [Amazon SQS Developer Guide](https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html).
7. **Secrets in environment files or images.** Use Secrets Manager/KMS and runtime roles; rotate credentials and restrict secret read permission to the workload.
8. **Untagged resources and missing budgets.** Cost ownership disappears; tag every resource and set budget/anomaly alerts before production traffic.
9. **Pretending managed services are portable.** IAM, event routing, and database features are AWS-specific; document accepted lock-in and test exit paths [Portability ADR].

## 9. Verified example

Path: `code/java-build-delivery/`.

```bash
cd code/java-build-delivery
./gradlew --no-daemon test build
```

Observed result: build successful with 40 tests and 0 failures on Java 27 and Spring Boot 4.2.1.

AWS-specific artifacts and tests:

- `delivery/aws/architecture.md` — ECS Fargate default, EKS/Lambda options, RDS/Aurora PostgreSQL, SQS/EventBridge, S3, KMS, Secrets Manager, VPC endpoints, multi-AZ, IAM/OIDC, explicit "No AWS resources are created" statement.
- `delivery/aws/iam-policy.json` — valid JSON policy with three scoped statements; `AwsArtifactsTest` loads it as YAML/JSON and `IamPolicyAudit` reports no findings. It contains no wildcard action/resource.
- `delivery/aws/cost-model.md` — `usage x unit price` formula, cost lines, NAT/VPC endpoint trade-off, observability, tagging, budgets, unit economics.
- `delivery/aws/portability-adr.md` — ADR-001 with Status, Context, Decision, Consequences, AWS SDK v2 adapters, OpenTelemetry, PostgreSQL, OCI seams.
- `aws/AwsArtifactsTest` (4 tests) verifies architecture coverage, policy validity and least-privilege audit, cost model content, and ADR structure.
- `aws/AwsLogicTest` (4 tests) verifies compute advisor choices, IAM wildcard and `NotAction` findings, cost model total/share/largest driver/drivers-above-threshold, and ADR missing-section validation.
- `aws/AwsComputeAdvisor`, `aws/IamPolicyAudit`, `aws/AwsCostModel`, and `aws/AdrDocument` implement the logic.
- No AWS account, credentials, or cloud resources were used.

## 10. Self-check

1. When would you choose ECS Fargate, EKS, Lambda, or EC2 for a Spring Boot service?
   - Fargate for a straightforward containerized API; EKS when the platform needs Kubernetes; Lambda for short event-driven work; EC2 for specialized compute or migration needs.
2. What does RDS Multi-AZ provide, and what does it not cover?
   - A synchronous standby in another AZ with automatic failover; it does not cover Region failure, accidental deletion, or logical corruption, which need backups/PITR and drills.
3. Why do SQS standard queues require idempotent consumers?
   - Standard queues provide at-least-once delivery, so the same message can be delivered more than once; consumers must deduplicate or make processing idempotent.
4. How do IAM roles and OIDC improve CI and workload security?
   - They issue short-lived credentials scoped to a workload or workflow and remove long-lived access keys.
5. Which cost drivers most often surprise backend teams?
   - NAT gateway processing, cross-AZ and internet data transfer, database I/O/storage, observability log/trace ingestion, and idle over-provisioned compute.
6. What belongs in a portability ADR?
   - Status, context, the decision, accepted lock-in, seams (ports/adapters, open formats), consequences, and an exit/restore test plan.

## 11. Sources

- AWS Well-Architected Framework — https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html
- Amazon ECS on AWS Fargate — https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html
- Amazon EKS User Guide — https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html
- AWS Lambda Developer Guide — https://docs.aws.amazon.com/lambda/latest/dg/welcome.html
- Amazon RDS User Guide — https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html
- Amazon Aurora User Guide — https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/CHAP_AuroraOverview.html
- Amazon SQS Developer Guide — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html
- Amazon EventBridge User Guide — https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html
- AWS IAM Security Best Practices — https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html
- AWS KMS Developer Guide — https://docs.aws.amazon.com/kms/latest/developerguide/overview.html
- AWS Secrets Manager User Guide — https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html
- Amazon S3 User Guide — https://docs.aws.amazon.com/AmazonS3/latest/userguide/Welcome.html
- AWS PrivateLink and VPC Endpoints — https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html
- AWS SDK for Java 2.x Developer Guide — https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html
- Maven Central: AWS SDK for Java v2 SQS metadata — https://repo1.maven.org/maven2/software/amazon/awssdk/sqs/maven-metadata.xml
- Research packet — `sources/excerpts/12-cloud-strategy-aws.md`

## 12. Changelog

- 2026-12-26: verified against AWS official documentation and Maven Central SQS metadata; lab `code/java-build-delivery/` built and tested on Java 27 (40 tests total, 8 AWS artifact/logic tests).

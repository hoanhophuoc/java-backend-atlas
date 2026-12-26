---
id: packet.12.cloud-strategy-aws
chapter: 12.cloud-strategy-aws
created: 2026-12-26
updated: 2026-12-26
versions: { java: "27", spring-boot: "4.2.1", aws-sdk-sqs: "2.61.7", postgresql: "19.0" }
status: complete
---

# Research Packet: Cloud Strategy and AWS for Java Backends

## Official excerpts (accessed 2026-12-26)

- AWS Well-Architected Framework — https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html
  - The framework organizes cloud architecture review around six pillars: operational excellence, security, reliability, performance efficiency, cost optimization, and sustainability.
- Amazon ECS on AWS Fargate — https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html
  - AWS Fargate is serverless compute for containers on Amazon ECS; tasks run without managing EC2 instances, and task definitions declare the container image, CPU, memory, ports, and environment.
- Amazon EKS User Guide — https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html
  - Amazon EKS is a managed Kubernetes service that runs the Kubernetes control plane and integrates with AWS networking, IAM, and observability services.
- AWS Lambda Developer Guide — https://docs.aws.amazon.com/lambda/latest/dg/welcome.html
  - AWS Lambda runs code in response to events and manages the compute fleet; functions are short-lived invocations, and the developer guide documents runtime, memory, timeout, and concurrency configuration.
- Amazon RDS User Guide — https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html
  - Amazon RDS is a managed relational database service with automated backups, point-in-time recovery, and Multi-AZ deployments that maintain a synchronous standby replica for failover.
- Amazon Aurora User Guide — https://docs.aws.amazon.com/AmazonRDS/latest/AuroraUserGuide/CHAP_AuroraOverview.html
  - Amazon Aurora is a MySQL- and PostgreSQL-compatible managed database with a distributed storage layer, read replicas, backup/restore, and Multi-AZ resilience.
- Amazon SQS Developer Guide — https://docs.aws.amazon.com/AWSSimpleQueueService/latest/SQSDeveloperGuide/welcome.html
  - Amazon SQS is a fully managed message queue service; standard queues provide at-least-once delivery and a dead-letter queue can capture messages that fail processing.
- Amazon EventBridge User Guide — https://docs.aws.amazon.com/eventbridge/latest/userguide/eb-what-is.html
  - Amazon EventBridge is a serverless event bus that routes events from producers to targets using rules and event patterns.
- AWS IAM Security Best Practices — https://docs.aws.amazon.com/IAM/latest/UserGuide/best-practices.html
  - Grant least privilege, use IAM roles and temporary credentials instead of long-lived access keys, avoid wildcard permissions, and use MFA for privileged users.
  - Workload identities such as ECS task roles, EKS Pod Identity/IRSA, and Lambda execution roles scope permissions to the workload; GitHub OIDC provides short-lived CI credentials.
- AWS KMS Developer Guide — https://docs.aws.amazon.com/kms/latest/developerguide/overview.html
  - AWS KMS creates and manages encryption keys; integrated AWS services use KMS keys for encryption at rest, and applications can use envelope encryption for their own data.
- AWS Secrets Manager User Guide — https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html
  - AWS Secrets Manager stores, retrieves, and rotates secrets such as database credentials through IAM-controlled API calls.
- Amazon S3 User Guide — https://docs.aws.amazon.com/AmazonS3/latest/userguide/Welcome.html
  - Amazon S3 is object storage; S3 Block Public Access and bucket policies restrict public exposure, and default encryption protects objects at rest.
- AWS PrivateLink and VPC Endpoints — https://docs.aws.amazon.com/vpc/latest/privatelink/what-is-privatelink.html
  - VPC endpoints provide private connectivity from a VPC to supported AWS services; gateway endpoints serve S3 and DynamoDB, while interface endpoints use elastic network interfaces in subnets.
- AWS SDK for Java 2.x Developer Guide — https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/home.html
  - AWS SDK for Java 2.x provides service clients such as `SqsClient`, synchronous and asynchronous clients, builders for region and credentials, and integration with the default credential provider chain.
- Maven Central: AWS SDK for Java v2 SQS metadata — https://repo1.maven.org/maven2/software/amazon/awssdk/sqs/maven-metadata.xml
  - Latest release at verification is 2.61.7.

## Books (in-scope locators)

- *Cloud Native Spring in Action*: Spring Boot deployment on cloud platforms, externalized configuration, production concerns.
- *Designing Data-Intensive Applications*: data storage, replication, partitioning, and consistency trade-offs for managed databases and queues.
- *Terraform Up & Running 3e* / *Infrastructure as Code 3e*: declarative infrastructure, state, modules, and review workflow.

## Lab evidence (`code/java-build-delivery/`, 2026-12-26)

- `delivery/aws/architecture.md` documents the ECS Fargate default, EKS option, Lambda event workers, RDS/Aurora PostgreSQL, SQS/EventBridge, S3, KMS, Secrets Manager, VPC endpoints, and reliability/security concerns; no AWS resources are created.
- `delivery/aws/iam-policy.json` grants scoped `sqs:SendMessage`, `s3:GetObject`, and `secretsmanager:GetSecretValue` for named resources; region condition on the secret.
- `delivery/aws/cost-model.md` lists cost lines and guardrails; `delivery/aws/portability-adr.md` is ADR-001 with status/context/decision/consequences.
- `aws.AwsComputeAdvisor`, `aws.IamPolicyAudit`, `aws.AwsCostModel`, `aws.AdrDocument`; tests `AwsArtifactsTest` (4) and `AwsLogicTest` (4) validate artifact content, JSON/YAML policy, cost math, ADR sections, and advisor choices.

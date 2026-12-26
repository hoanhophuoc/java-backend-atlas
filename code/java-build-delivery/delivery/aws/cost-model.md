# AWS cost model and review

Prices change by Region, commitment, and architecture. Use the AWS Pricing Calculator or the Price List API for
current rates; the lab never hard-codes a monthly bill and creates no cloud resources. Model each line as
`usage x unit price`.

## Cost lines to model

| Line | Usage variable | Default review |
|---|---|---|
| Compute | task count x vCPU x memory x hours | right-size requests; compare Fargate Spot and Graviton |
| Database | instance class x hours + storage + backups | Multi-AZ cost vs RTO/RPO; Aurora I/O and storage |
| Queueing | requests + payload size | SQS request cost vs self-managed broker ops |
| Object storage | stored GB + requests + retrieval | lifecycle rules to infrequent access |
| Data transfer | internet egress + cross-AZ traffic | keep chatty calls in one AZ when tolerable |
| NAT gateway | processed GB + hours | VPC endpoints for S3, SQS, Secrets Manager, KMS |
| Observability | logs ingested + metrics + traces | sampling, retention, log levels |
| CI/CD | build minutes + registry storage | cache, concurrency limits, artifact retention |

## Guardrails

- Tag every resource with `application`, `environment`, `owner`, and `cost-center`.
- Create AWS Budgets alarms and anomaly detection before production traffic.
- Review unit cost per request or per tenant, not only the total bill.
- Include operations labor and migration cost, not only the AWS invoice.
- Use Savings Plans or Reserved Instances only after the baseline is stable; keep variable load on Spot or Fargate.

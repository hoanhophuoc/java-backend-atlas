# AWS (Credits Reservations)

AWS credits ($100 sign-up + $100 activity credit, up to 6 months as researched
2026-12-17; SageMaker eligible) are a **reserve**, not the first choice for
batch experiments. Check everything before spending credits.

## Mandatory checks before any AWS run

```bash
aws freetier get-account-plan-state        # FREE vs PAID plan and feature access
aws configure list                         # confirm profile and Region
```

Also check:

- **Region:** new AWS experience projects share a single Region determined by
  the contact address. Regional resources (SageMaker, Batch, EC2, ECS) must be
  created in the project Region. Do not create Regional resources in
  `us-east-1` (only global services like CloudFront/WAF/CloudWatch Logs live
  there). Confirm in AWS Settings > View all projects > Overview > Additional
  Info > Region, or `~/.aws/config`.
- **Spend limit:** check AWS Settings > Billing. A spend limit pauses the
  project; only project owners can modify it.
- **Budget alarm:** create a small budget alarm before launching GPU instances.
- **No long-lived access keys in code.** Use profiles/roles; never commit
  credentials.

## When to use it

- SageMaker processing / training jobs that fit within credits and finish
  quickly.
- ECS/Fargate or EC2 batch inference when Kaggle/Colab quotas are exhausted.
- **Never** use AWS to upload copyrighted books to third-party endpoints.

## Cleanup

Stop/delete every endpoint, notebook instance, and volume you create. Credits
do not cover resources left running after the task.

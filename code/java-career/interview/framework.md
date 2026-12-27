# 45-Minute System Design Interview Framework

A design interview is a structured reasoning exercise under ambiguity. The interviewer wants to
see how you clarify requirements, estimate, choose components, explain trade-offs, and handle
failure. Google's structured interview guidance recommends consistent questions, detailed notes,
and a rubric with clear anchors; this framework pairs that with architecture-design references.

Sources:
- Google re:Work structured interviewing: <https://rework.withgoogle.com/intl/en/guides/a-guide-to-structured-interviewing-for-better-hiring-practices>
- AWS Well-Architected general design principles: <https://docs.aws.amazon.com/wellarchitected/latest/framework/general-design-principles.html>
- Azure architecture design principles: <https://learn.microsoft.com/en-us/azure/architecture/guide/design-principles/>

## Timeboxes

| Minutes | Phase | Output |
|---|---|---|
| 0-5 | Clarify | Functional requirements, non-functional requirements/SLOs, out-of-scope, constraints |
| 5-10 | Estimate | Daily active users, QPS average/peak, read/write split, storage, bandwidth, headroom |
| 10-20 | High-level design | API outline, data model, partition key, component diagram |
| 20-35 | Deep dive | Bottlenecks, hot keys, indexing, caching, queues, consistency, retries |
| 35-42 | Failures, security, trade-offs | Timeouts, idempotency, backpressure, authn/authz, abuse, at least two options |
| 42-45 | Summary and evolution | Recap decisions, assumptions, risks, next steps if scale grows |

## Opening checklist

- Confirm who the users are and the top three user journeys.
- Ask for scale numbers; if the interviewer says "you choose", state assumptions aloud.
- Define latency and availability targets as service-level objectives, not vague "fast" wording.
- Name what is out of scope so the design stays focused.
- Repeat the requirements in one sentence before drawing.

## Diagram recipe

1. Client and edge: DNS, load balancer/API gateway, CDN for static assets.
2. Stateless application tier: API service, auth, rate limiting, idempotency key handling.
3. Data tier: primary database, read replicas or cache, object storage if needed.
4. Async path: queue or log, workers, dead-letter topic, retry policy.
5. Operations: metrics, logs, traces, health checks, alerts, runbooks.

## Deep-dive prompts

- What is the read/write ratio and which path is the bottleneck?
- Which key or partition becomes hot, and how do you split or aggregate it?
- What happens on timeout, retry, duplicate message, or partial failure?
- Which data is strongly consistent, and which can be eventually consistent?
- How do you invalidate cache entries and bound stale reads?
- How do you authenticate users, authorize actions, and prevent abuse?
- What changes at 10x traffic, 10x data, or a multi-region requirement?

## Communication habits

- Narrate assumptions and decisions; silence hides your reasoning.
- Check in at phase boundaries: "I will spend the next five minutes on estimates."
- Treat hints as new information; update the design instead of defending the first idea.
- Compare at least two viable options and name what would change your mind.
- Leave two minutes to summarize decisions, open risks, and evolution.

## Failure modes to avoid

- Starting with technology names before requirements.
- Drawing a diagram with no read/write path or data store.
- Computing QPS with wrong units or ignoring peak and headroom.
- Claiming exactly-once delivery without an idempotency mechanism.
- Skipping failure, security, and cost trade-offs.

Related: [`DesignAnswerValidator.java`](../src/main/java/bible/career/interview/DesignAnswerValidator.java)

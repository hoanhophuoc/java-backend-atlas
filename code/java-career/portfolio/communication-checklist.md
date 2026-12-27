# Communication Checklist

Adapt the message to the audience, lead with the decision or ask, and keep evidence visible. Google
Technical Writing courses cover clear technical documents and helpful error messages
(<https://developers.google.com/tech-writing/overview>).

## Audience matrix

| Audience | Lead with | Include | Avoid |
|---|---|---|---|
| Engineer | Technical change and evidence | API/data model, failure modes, test results, rollback | Marketing language, hidden assumptions |
| Manager | Outcome, risk, and ask | Impact, timeline, decision needed, trade-offs | Raw logs, unexplained jargon |
| Product | User impact and options | Scope, constraints, metrics, recommended option | Deep implementation detail |
| Customer | What changed and what to do | Service impact, timeline, workaround, link | Internal systems, blame, speculation |

## Status update template

```text
Subject: <service/change> status — <date>

Summary: <one or two sentences, under 280 characters>
Impact: <who is affected and how>
Facts:
- <verifiable fact with metric or link>
- <verifiable fact with metric or link>
Next steps:
- <owner> — <action> — <date>
Ask: <decision or support needed, or "none">
```

## Incident communication rules

- State what is known, what is unknown, and when the next update will arrive.
- Give impact in customer terms and avoid root-cause guesses before evidence.
- Use one incident channel and one incident commander for updates.
- Keep a timeline of decisions and link dashboards, logs, and runbooks.
- After resolution, publish a postmortem with actions and owners; thank responders.

## Design review / RFC checklist

- [ ] Problem and goals are one short paragraph each.
- [ ] Non-goals and constraints are explicit.
- [ ] At least two options are compared on cost, reliability, and complexity.
- [ ] Decision and consequences are recorded.
- [ ] Rollout, migration, and rollback are covered.
- [ ] Open questions have owners and dates.
- [ ] Reviewers can find code, diagrams, and evidence links.

## Demo checklist

- [ ] 5-10 minute timebox and one clear story arc.
- [ ] Runnable path and offline fallback prepared before the session.
- [ ] Proof points show evidence, not adjectives.
- [ ] Q&A topics anticipated, including "why not X?" and "what breaks at 10x?".

## Feedback and review loop

Ask a peer to review a README, case study, or update for one thing: whether the decision is obvious
within 60 seconds. Revise and re-check links before publishing. Never publish customer secrets,
private URLs, unreleased roadmap details, or credentials. The executable checklist is
`CommunicationValidator.findings(...)` in
[`CommunicationValidator.java`](../src/main/java/bible/career/portfolio/CommunicationValidator.java).

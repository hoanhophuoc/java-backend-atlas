# Suppression register

Every suppression needs a rule id, a concrete justification, an owner, and an expiry date.
Expired or unjustified suppressions fail review.

| Id | Rule | Justification | Owner | Expires |
|---|---|---|---|---|
| SUP-001 | java:S1186 | Constructor is intentionally empty for the framework proxy; behavior is covered by the context test. | platform-engineering | 2027-03-31 |
| SUP-002 | java:S1128 | Unused import in a generated sample fixture that documents the analyzer's baseline; remove when fixture is regenerated. | platform-engineering | 2027-01-31 |

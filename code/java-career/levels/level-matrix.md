# Level Matrix

This matrix is a worked example, not a universal ladder. GitLab publishes its own engineering
career framework and Dropbox separates level expectations (scope, collaborative reach, impact
levers) from role behaviors; use your company's calibrated rubric as the authority.

Source anchors:
- GitLab Engineering Career Framework: <https://handbook.gitlab.com/handbook/engineering/careers/matrix/>
- Dropbox Engineering Career Framework: <https://dropbox.github.io/dbx-career-framework/>

## Scope progression

| Level | Scope | Autonomy | Leverage |
|---|---|---|---|
| Junior | Task-scoped | Owns well-defined tasks with review support | Builds fundamentals, tests, and review habits |
| Mid | Feature-scoped | Owns features end to end within a team | Handles feature ambiguity and reviews peers |
| Senior | System-scoped | Owns technical direction for a system or domain | Drives designs, reliability, and cross-team alignment |
| Staff | Organization-scoped | Leads technical domains and multi-team programs | Sets strategy, multiplies teams, resolves ambiguity |

## Competency expectations

| Competency | Junior | Mid | Senior | Staff |
|---|---|---|---|---|
| Technical depth | Uses Java 27 and Spring Boot conventions with guidance | Designs current Java/Spring features | Sets system technical direction | Sets domain strategy across teams |
| Delivery | Completes small tested changes | Owns a feature through rollout | Leads multi-phase delivery | Leads multi-team programs |
| Design | Implements agreed designs | Breaks features into APIs and seams | Owns architecture decisions | Guides organization architecture |
| Quality | Writes focused tests | Improves coverage and prevents repeats | Raises team quality bars | Builds quality systems |
| Operations | Uses logs and runbooks | Instruments features and handles team issues | Owns SLOs and reliability | Builds reliability practices |
| Security | Applies validation and secret rules | Threat-models feature changes | Owns cross-service remediation | Drives organization posture |
| Collaboration | Shares context early | Coordinates across roles | Aligns cross-team dependencies | Aligns without authority |
| Communication | Writes clear updates | Turns ambiguity into written scope | Writes decision records | Communicates strategy |
| Mentoring | Learns from reviews | Mentors juniors | Grows mid-level engineers | Multiplies senior engineers |
| Ownership | Follows through on assigned work | Proposes nearby improvements | Owns ambiguous domain roadmaps | Owns high-leverage org problems |

## How to use it

1. Replace each row with your company's current expectations and calibration notes.
2. Map recent work to evidence, not tenure or title.
3. Agree 2-3 gaps with your manager and choose one stretch project for each gap.
4. Re-check the matrix every review cycle; ladders change.

The executable reference is `LevelMatrix.referenceMatrix()` in
[`LevelMatrix.java`](../src/main/java/atlas/career/levels/LevelMatrix.java).

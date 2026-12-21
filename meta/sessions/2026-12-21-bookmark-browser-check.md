# Session 2026-12-21 — Browser Check of 17 Non-OK Bookmark Links

## Done

- Opened the 17 non-(bot/WAF/local-DNS) links from `link-issues.json` in fresh
  Chromium tabs (incognito) and checked the final URL, title, content type, and page
  text. The categories were `timeout` (1), `tls_error` (2), `connection_error` (9),
  `auth_required` (1), `rate_limited` (1), and `bad_request_400` (3).
- Result: 14 load normally in the browser; 1 is a local DNS intercept; 2 are
  removal candidates (see below).
- No bookmark files were changed during the browser-check step itself. After owner
  approval, the two candidates were added to `deletions.csv` and removed in the
  follow-up cleanup (`meta/sessions/2026-12-21-bookmark-two-link-cleanup.md`).

## Results

Removed via `deletions.csv` after owner approval:

- **ID 1184** — `https://nodeflair.com/salaries?page=3&user_submitted_only=false&seniorities%5B%5D=junior&seniorities%5B%5D=intern&countries%5B%5D=Vietnam`
  - Chromium showed Cloudflare **524: A timeout occurred** ("The origin web server
    timed out responding to this request") and the reload hung.
- **ID 83** — `https://takeielts.britishcouncil.org/sites/default/files/ielts_speaking_band_descriptors.pdf`
  - The PDF no longer loads. The URL redirects to the generic Academic practice page
    `https://takeielts.britishcouncil.org/prepare/ielts-free-practice-mock-tests/academic`.

Keep (load normally or blocked only by local network):

- **ID 876** `https://db-engines.com/en/ranking` loads in Chromium with title
  "DB-Engines Ranking"; the curl TLS chain error is a checker false alarm.
- **ID 374** `https://polymarket.com/` fails only because local DNS maps it to
  `125.212.193.174` (ISP address); public DNS gives Cloudflare `104.18.34.205` /
  `172.64.153.51`. This is a local network intercept, not a broken URL.
- British Council (8 links load normally):
  - `learnenglish.britishcouncil.org/free-resources`
  - `learnenglish.britishcouncil.org/free-resources/grammar/english-grammar-reference`
  - `learnenglish.britishcouncil.org/skills/writing` (redirects to `/free-resources/writing`)
  - `takeielts.britishcouncil.org/take-ielts/prepare/free-ielts-english-practice-tests`
  - `takeielts.britishcouncil.org/take-ielts/prepare/free-ielts-english-practice-tests/ielts-on-computer/familiarisation-test`
  - `www.britishcouncil.vn/en/exam/ielts/cancellation-refund-policy`
  - `www.britishcouncil.vn/sites/default/files/ielts_id_policy_-_vie_20241219.pdf` (PDF)
  - `www.britishcouncil.vn/thi/ielts/ket-qua`
- **ID 1703** `https://social.rust-lang.org/@rust` loads as the public Mastodon
  profile; "Log in" is shown only for actions, not for reading.
- **ID 3156** `https://www.expedia.com/` loads normally (HTTP 429 was temporary).
- Facebook (3 links load normally): **ID 3243**
  `https://developers.facebook.com/blog/`, **ID 1472**
  `https://research.facebook.com/publications/scaling-memcache-at-facebook/`,
  **ID 3147** `https://www.facebook.com/ScholarshipforVietnameseStudents`.

## Open / skipped

- Removal of IDs 1184 and 83 was approved and applied; no raw Chrome export was edited.
- 94 bot/WAF-blocked links remain unverified by a real browser.
- Chrome holds the 6 deleted links (IDs 531, 600, 1164, 1637, 1184, 83) until the
  owner re-imports `bookmarks_organized.html`.

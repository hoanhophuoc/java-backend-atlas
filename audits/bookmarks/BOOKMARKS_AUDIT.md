# Bookmarks Audit Report

- Source: `/home/phuochoan/Projects/Bookmark/bookmarks_organized.html` (read-only curated pipeline output; the owner's bookmark repo in `Projects/Bookmark` owns sync, classification and link status; the original Chrome export is never modified by this repository)
- Parsed anchors: **2116** = **2069** real bookmarks + **47** `_Review/Suggested` candidates
- Unique URLs: **2116** | unique titles: 2086
- Folders used: **237**
- Personal links (`Cá nhân (Life & Media)`): **303** | `_Review`: **48** (suggested 47 + archive 1 + dead archive 0)
- YouTube links: 252 | GitHub links: 220

## By topic

| Topic | Links | Share |
|---|---:|---:|
| architecture-cs | 458 | 21.6% |
| other-languages | 352 | 16.6% |
| personal | 303 | 14.3% |
| dev-tools | 229 | 10.8% |
| java-spring | 219 | 10.3% |
| devops-cloud | 210 | 9.9% |
| learning | 120 | 5.7% |
| career | 108 | 5.1% |
| database | 69 | 3.3% |
| review | 48 | 2.3% |

## Top 25 domains

| Domain | Links |
|---|---:|
| www.youtube.com | 252 |
| github.com | 219 |
| www.google.com | 103 |
| mydramalist.com | 86 |
| en.wikipedia.org | 70 |
| learn.microsoft.com | 35 |
| go.dev | 22 |
| docs.oracle.com | 16 |
| roadmap.sh | 15 |
| doc.rust-lang.org | 15 |
| www.coursera.org | 14 |
| csdiy.wiki | 14 |
| viblo.asia | 13 |
| aws.amazon.com | 12 |
| vi.wikipedia.org | 12 |
| www.cncf.io | 11 |
| www.reddit.com | 9 |
| www.oracle.com | 8 |
| docs.spring.io | 8 |
| stackoverflow.com | 6 |
| www.geeksforgeeks.org | 6 |
| dev.to | 6 |
| www.jetbrains.com | 6 |
| www.edx.org | 6 |
| devops.vn | 6 |

## Top subfolders (2-level)

| Folder | Links |
|---|---:|
| _Review/Suggested/Architecture & System Design | 34 |
| Dev Tools & Repos/Community/Developer Surveys & Reports | 19 |
| Java & Spring Boot/Community/News & Ecosystem | 18 |
| Architecture & CS/AI & LLM/AI Coding Agents & IDEs | 18 |
| Career & Interview/Job Search/Company Career Pages | 18 |
| Other Languages/C & C++/C Programming & Fundamentals | 18 |
| Dev Tools & Repos/Community/Engineering & Company Blogs | 17 |
| Cloud & DevOps/AWS/Core Infrastructure | 17 |
| Architecture & CS/AI & LLM/Agent Frameworks & Tooling | 17 |
| Architecture & CS/CS Fundamentals/Data Structures & Visualizations | 17 |
| Career & Interview/Technology & Skill Roadmaps | 17 |
| Other Languages/Go/Docs, Blog & Reference | 17 |
| Other Languages/Go/Talks, Videos & Courses | 17 |
| Learning/English & IELTS/Video bài giảng & Live | 17 |
| Cá nhân (Life & Media)/Phim & TV/Phim Trung Quốc (Cổ trang & Lịch sử) | 17 |
| Cá nhân (Life & Media)/Phim & TV/Truy vấn phim lẻ Âu Mỹ | 17 |
| Architecture & CS/CS Fundamentals/Problem Solving & LeetCode | 16 |
| Architecture & CS/Security & Cryptography/Authentication & Auth Protocols | 16 |
| Architecture & CS/Software Design/Clean Architecture & SOLID | 16 |
| Architecture & CS/System Design/Truy vấn kiến trúc & patterns | 16 |
| Other Languages/Web & Frontend/CSS & UI Styling | 16 |
| Cá nhân (Life & Media)/Tiện ích/Hệ điều hành & Phần mềm | 16 |
| Dev Tools & Repos/Collaboration & Issue Trackers/Project Management | 15 |
| Dev Tools & Repos/Community/Tech News & Portals | 15 |
| Dev Tools & Repos/GitHub & Open Source Repos | 15 |
| Architecture & CS/AI & LLM/Agent Skills & Prompt Packs | 15 |
| Architecture & CS/AI & LLM/ML & DL Courses | 15 |
| Architecture & CS/Learning/MOOC Catalogs & Provider Portals | 15 |
| Architecture & CS/Security & Cryptography/Application Security & Vulnerabilities | 15 |
| Architecture & CS/System Design/Real-world Case Studies | 15 |

## Topic notes

- `java-spring` and `database` feed the Bible directly as tier-3 supplementary sources.
- `architecture-cs`, `devops-cloud`, `dev-tools` are in scope as supporting material.
- `other-languages`, `learning`, `career` are adjacent; audited but not part of the Java/backend Bible.
- `personal` links are excluded from the Bible; `_Review` is the owner's triage queue.
- Source-of-truth hierarchy: official docs > books > bookmarks/blogs/videos. A bookmark is never treated as authoritative when an official source exists.

## Link health (cached)

- Checked URLs: **2116** of 2116
- Per-link specific issues: `audits/bookmarks/link-issues.md` (`scripts/diagnose_links.py`; bot/WAF challenges, local DNS block, TLS, 404…).
| Status class | Count |
|---|---:|
| blocked | 113 |
| client_error | 5 |
| dead | 9 |
| error | 32 |
| ok | 1953 |
| server_error | 4 |

### Non-OK links (163; first 100) — full detail in `link-issues.md`

| Title | URL | Status | Specific issue |
|---|---|---|---|
| Maven Repository: Search/Browse/Explore | https://mvnrepository.com/ | blocked (403) | blocked |
| 'java' tag wiki - Stack Overflow | https://stackoverflow.com/tags/java/info | blocked (403) | blocked |
| Java help/tutorials/questions | https://www.reddit.com/r/javahelp/ | error (None) | error |
| Java Programming | https://www.reddit.com/r/JavaProgramming/ | error (None) | error |
| Java Programming - Oracle Forums | https://forums.oracle.com/ords/apexds/domain/dev-community/category/java_programming | blocked (403) | blocked |
| Learn Java | https://www.reddit.com/r/learnjava/ | error (None) | error |
| Evolving Java news and case studies - InfoQ | https://www.infoq.com/java/ | client_error (405) | client_error |
| Java News/Tech/Discussion/etc. No programming help, no learning Java | https://www.reddit.com/r/java/ | error (None) | error |
| Java Resources | https://dzone.com/java | blocked (403) | blocked |
| New Java Libraries 2026 | https://libs.tech/java | server_error (523) | server_error |
| Ops.java: The Destination for Java Administrators | https://ops.java/ | blocked (403) | blocked |
| Oracle Blogs / Java | https://blogs.oracle.com/java/ | blocked (403) | blocked |
| Java Issue Tracker - Home - Java Issue Tracker | https://bugs.java/ | blocked (403) | blocked |
| JDK Releases | https://ops.java/releases/ | blocked (403) | blocked |
| Java SE 21 Developer Professional / Oracle University | https://education.oracle.com/java-se-21-developer-professional/pexam_1Z0-830 | blocked (403) | blocked |
| generics - Difference between <? super T> and <? extends T> in Java - Stack… | https://stackoverflow.com/questions/4343202/difference-between-super-t-and-extends-t-in-java/33246935 | blocked (403) | blocked |
| Home - About - OpenJDK Wiki | https://wiki.openjdk.org/ | blocked (403) | blocked |
| JavaFX Migration Guide - OpenJFX - OpenJDK Wiki | https://wiki.openjdk.org/spaces/OpenJFX/pages/162889752/JavaFX+Migration+Guide | blocked (403) | blocked |
| List Index - openjdk.org | https://mail.openjdk.org/mail/lists/ | blocked (403) | blocked |
| Main - Mission Control - OpenJDK Wiki | https://wiki.openjdk.org/spaces/jmc/overview | blocked (403) | blocked |
| Main - OpenJFX - OpenJDK Wiki | https://wiki.openjdk.org/spaces/OpenJFX/pages/8257538/Main | blocked (403) | blocked |
| Jenkov.com Tech & Media Labs | https://jenkov.com/ | error (None) | error |
| How We Actually Pushed Spring Boot To 1M Requests/Second | https://the-java-architect.medium.com/how-we-actually-pushed-spring-boot-to-1m-requests-second-eb1e4b0228f4?sk=f0e71ee9a19e42484bdfd8e71e8a92d1 | blocked (403) | blocked |
| The Dirty Secret Behind 1M RPS Spring Boot Systems (It’s Not the Code) | https://medium.com/@kotiavula6/the-dirty-secret-behind-1m-rps-spring-boot-systems-its-not-the-code-493ab4ad3af0?sk=d6748bdf9682c3602703872d34b50260 | error (None) | error |
| SpringBoot | https://www.reddit.com/r/SpringBoot/ | error (None) | error |
| Home of Project Management / Project Management Institute | https://www.pmi.org/ | blocked (403) | blocked |
| Resource Search / Scrum.org | https://www.scrum.org/resources | blocked (403) | blocked |
| The Matrix Organization | https://www.pmi.org/learning/library/matrix-organization-structure-reason-evolution-1837 | blocked (403) | blocked |
| DB-Engines Ranking - popularity ranking of database management systems | https://db-engines.com/en/ranking | error (None) | error |
| Netflix TechBlog | https://netflixtechblog.com/ | blocked (403) | blocked |
| News for Developers / Facebook Developers | https://developers.facebook.com/blog/ | client_error (400) | client_error |
| Oracle Blogs | https://blogs.oracle.com/ | blocked (403) | blocked |
| Home / ACM Queue | https://queue.acm.org/ | blocked (403) | blocked |
| InfoQ: Software Development News, Trends & Best Practices - InfoQ | https://www.infoq.com/ | client_error (405) | client_error |
| Product Hunt – The best new products in tech. | https://www.producthunt.com/ | blocked (403) | blocked |
| The New Stack / DevOps, Open Source, and Cloud Native News | https://thenewstack.io/ | blocked (403) | blocked |
| Add a little magic to your files – Figma | https://www.figma.com/community | blocked (403) | blocked |
| Windows UI kit / Figma | https://www.figma.com/community/file/1440832812269040007 | blocked (403) | blocked |
| 5 million+ Stunning Free Images to Use Anywhere - Pixabay | https://pixabay.com/ | blocked (403) | blocked |
| Beautiful Free Images & Pictures / Unsplash | https://unsplash.com/ | blocked (401) | blocked |
| Free Brand Logos Logo Icon Pack - 90 Free Download Logos Logo Icons / IconScout | https://iconscout.com/free-icon-pack/brand-logos-1 | blocked (403) | blocked |
| Free Stock Photos, Royalty Free Stock Images & Copyright Free Pictures · Pexels | https://www.pexels.com/ | blocked (403) | blocked |
| APILayer: 40+ Production-Ready APIs, One Account, One Key | https://apilayer.com/ | blocked (403) | blocked |
| Lucidchart / Diagramming Powered By Intelligence | https://www.lucidchart.com/pages/landing?km_CPC_CampaignId=369684520&km_CPC_AdGroupID=1225955648609265&km_CPC_Keyword=lucidchart&km_CPC_MatchType=e&km_CPC_ExtensionID=%7Bextensionid%7D&km_CPC_Network=o&km_CPC_AdPosition=&km_CPC_Creative=&km_CPC_TargetID=kwd-76622376819042%3Aloc-166&km_CPC_Country=142897&km_CPC_Device=c&km_CPC_placement=&km_CPC_target=&mkt_query=lucidchart | blocked (403) | blocked |
| What Is a Flowchart? / Lucidchart | https://lucid.co/diagram/flowchart/tutorial | blocked (403) | blocked |
| Business Software and Services Reviews / G2 | https://www.g2.com/ | blocked (403) | blocked |
| Trustpilot Reviews: Experience the power of customer reviews | https://www.trustpilot.com/ | blocked (403) | blocked |
| Business Intelligence and Analytics Software / Tableau | https://www.tableau.com/ | blocked (403) | blocked |
| Apache Hadoop vs Spark. “In a world drowning in data, how do… | https://medium.com/@heyamit10/apache-hadoop-vs-spark-f846060931c8 | error (None) | error |
| Hadoop và Apache Spark: Sức Mạnh Đằng Sau Dữ Liệu Lớn / Gamma | https://gamma.app/docs/Hadoop-va-Apache-Spark-Suc-Manh-ang-Sau-Du-Lieu-Lon-7plx5bekisgo7we?mode=doc | blocked (403) | blocked |
| MySQL :: MySQL 26.10 Reference Manual | https://dev.mysql.com/doc/refman/26.10/en/ | blocked (403) | blocked |
| MySQL :: MySQL Forums | https://forums.mysql.com/ | blocked (403) | blocked |
| News / mysql | https://blogs.oracle.com/mysql/category/msq-announcements | blocked (403) | blocked |
| PostgREST Documentation — PostgREST 14 documentation | https://docs.postgrest.org/en/stable/ | blocked (429) | blocked |
| Access AWS Expert Solutions & Authoritative Knowledge - AWS re:Post | https://repost.aws/ | blocked (403) | blocked |
| Cantrill – Learning & Certification | https://learn.cantrill.io/l/products?sortKey=name&sortDirection=asc&courseCategory=AWS | dead (404) | dead |
| Newest 'kubernetes' Questions - Server Fault | https://serverfault.com/questions/tagged/kubernetes?newreg=b201bbf4cb9942d39ba7a4347edcbe38 | blocked (403) | blocked |
| Newest 'kubernetes' Questions - Server Fault | https://serverfault.com/questions/tagged/kubernetes | blocked (403) | blocked |
| Software Supply Chain Solutions for DevOps & Security / JFrog | https://jfrog.com/ | blocked (403) | blocked |
| Đặt mua dịch vụ mới - DataOnline.vn / ONLINE DATA COMPANY LIMITED | https://my.dataonline.vn/?cmd=cart&action=add&id=177 | blocked (403) | blocked |
| Learning Center / Cloudflare | https://www.cloudflare.com/learning/ | blocked (403) | blocked |
| Home - Stack Overflow for Agents | https://agents.stackoverflow.com/all?sort=hot | blocked (403) | blocked |
| Grok – Code Generation & App Builders | https://grok.com/build | blocked (403) | blocked |
| DeepSeek - Into the Unknown | https://chat.deepseek.com/ | blocked (403) | blocked |
| Grok – Conversational Assistants | https://grok.com/ | blocked (403) | blocked |
| Perplexity – Conversational Assistants | https://www.perplexity.ai/ | blocked (403) | blocked |
| Agent Arena Leaderboard: AI Agent Rankings & Benchmarks | https://arena.ai/leaderboard/agent | blocked (403) | blocked |
| Kaggle: Your Machine Learning and Data Science Community | https://www.kaggle.com/ | dead (404) | dead |
| Mathworks – Machine Learning & Data Science | https://www.mathworks.com/products/matlab.html | blocked (403) | blocked |
| Important and Useful links from all over the LeetCode - Discuss - LeetCode | https://leetcode.com/discuss/post/665604/important-and-useful-links-from-all-over-ocy8/ | blocked (403) | blocked |
| LeetCode 75 - Study Plan - LeetCode | https://leetcode.com/studyplan/leetcode-75/ | blocked (403) | blocked |
| The Pareto Problem Set - LeetCode | https://leetcode.com/problem-list/2yvx2ha6/ | blocked (403) | blocked |
| Top 100 Liked - Study Plan - LeetCode | https://leetcode.com/studyplan/top-100-liked/ | blocked (403) | blocked |
| Expanded Main Page - OSDev Wiki | https://wiki.osdev.org/Expanded_Main_Page | blocked (403) | blocked |
| ROSALIND / Problems / Locations | https://rosalind.info/problems/locations/ | blocked (403) | blocked |
| Sphere Online Judge (SPOJ) | https://www.spoj.com/ | blocked (403) | blocked |
| Class Central • Find the best courses, wherever they exist. | https://www.classcentral.com/ | blocked (403) | blocked |
| Activity based Authorization Vs Role Based Authorization | https://www.oodlestechnologies.com/blogs/activity-based-authorization-vs-role-based-authorization/ | blocked (403) | blocked |
| Medium – Clean Architecture & SOLID | https://medium.com/@rudrakshnanavaty/clean-architecture-7c1b3b4cb181 | error (None) | error |
| Event Sourcing - Presentation | https://www.canva.com/design/DAGs9pvsieU/Z7Nfz1u9JNqkziz9G2P9tA/edit | blocked (403) | blocked |
| Event-Driven Architecture (EDA): Building Scalable and Resilient Systems | https://www.canva.com/design/DAGtrFzOw9g/YXGM3SeomHsqC2rCkXbnBA/edit | blocked (403) | blocked |
| Rate limiting in Golang HTTP client / by Melchi Salins / MFloW / Medium | https://medium.com/mflow/rate-limiting-in-golang-http-client-a22fba15861a | error (None) | error |
| Everything you need to know about Design Systems | https://uxdesign.cc/everything-you-need-to-know-about-design-systems-54b109851969 | blocked (403) | blocked |
| Day 1 Interview Questions / HackerRank | https://www.hackerrank.com/interview/preparation-kits/one-week-preparation-kit/one-week-day-one/challenges | blocked (403) | blocked |
| The HackerRank Interview Preparation Kit / HackerRank | https://www.hackerrank.com/interview/interview-preparation-kit | blocked (403) | blocked |
| Grab your dream role / Grab Careers | https://www.grab.careers/en/jobs/?search=&team=Internship&country=Vietnam&pagesize=20#results | dead (404) | dead |
| MBCareersWeb | https://careers.mbbank.com.vn/ | dead (404) | dead |
| Fiverr / Freelance services marketplace / Find top global talent | https://www.fiverr.com/ | blocked (403) | blocked |
| Freelancer Việt Nam - Lựa chọn số 1 của doanh nghiệp - vLance.vn | https://www.vlance.vn/ | blocked (403) | blocked |
| Log In to Your Account / Upwork | https://www.upwork.com/ab/account-security/login?redir=%2Fab%2Fcreate-profile%2Fmin%2Fresume-import | blocked (403) | blocked |
| Tuyển dụng nhân sự, việc làm freelance, việc làm full-time nhanh nhất | https://freelancerviet.vn/ | server_error (500) | server_error |
| Upwork / Hire Top Freelance Talent with Confidence | https://www.upwork.com/ | blocked (403) | blocked |
| Job Search & Recruitment | https://jobs.vn.indeed.com/?from=gnav-jobsearch--indeedmobile&vjk=65fb070166f344ec | blocked (403) | blocked |
| Recommended Jobs For You / Glassdoor Job Search | https://www.glassdoor.com/Job/index.htm | blocked (403) | blocked |
| Remote Jobs / Work from Home jobs | https://www.remoterocketship.com/?page=1&sort=DateAdded | blocked (403) | blocked |
| The #1 Comprehensive and Reliable Tech Salaries In Asia / NodeFlair | https://nodeflair.com/salaries?page=3&user_submitted_only=false&seniorities%5B%5D=junior&seniorities%5B%5D=intern&countries%5B%5D=Vietnam | error (None) | error |
| Harvard – CV Templates & ATS Guides | https://hwpi.harvard.edu/files/ocs/files/gsas-cvs-and-cover-letters.pdf | blocked (403) | blocked |
| HỌC BỔNG THẠC SỸ FULBRIGHT NĂM HỌC 2026-2027 | https://vn.usembassy.gov/vi/hoc-bong-thac-sy-fulbright/ | blocked (403) | blocked |
| The Modern Java Developer Roadmap You Need in the AI Era | https://medium.com/@harrymarkjava/the-modern-java-developer-roadmap-you-need-in-the-ai-era-bac60aa24608 | error (None) | error |
| NuGet Gallery / Packages | https://www.nuget.org/packages | dead (404) | dead |

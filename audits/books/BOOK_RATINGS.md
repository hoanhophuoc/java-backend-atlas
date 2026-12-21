# Book Ratings and Reputation — Active In-Scope Library

**Generated:** 2026-12-21  
**Scope:** 104 active in-scope books (83 core-backend + 21 foundational-se)  
**Data:** `sources/registry/book-ratings.json`  
**Source:** Goodreads `book/auto_complete` JSON, retrieved 2026-12-21

Ratings are a **reputation signal only**, never an archive rule. Edition checks,
supersession reasoning and gap facts remain in `BOOK_VERIFICATION.md` and
`GAP_ANALYSIS.md`. Where Goodreads has no usable record, the value is `n/a`.

## Method

- Queried Goodreads autocomplete for each active in-scope title + first author
  (short title/first-author surname and full title/first author); accepted a candidate
  only when title tokens overlapped and an author token matched.
- When several candidates matched, picked the one with the most ratings; the matched
  Goodreads title/author is stored per record. The matched entry may be another
  printing/edition of a multi-edition book (recorded raw in the JSON ledger).
- Evidence URL = `https://www.goodreads.com/book/show/<bookId>`; `verified_at` = 2026-12-21.
- Flags: `thin sample` = fewer than 25 Goodreads ratings; `< 4.0` = average below 4.0;
  `no ratings` = Goodreads entry exists with 0 ratings; `no match` = no autocomplete result.

## Summary

- Active in-scope books covered: **104**
- Rated on Goodreads: **102**
- Entry exists with 0 ratings: **1**
- No Goodreads match (`n/a`): **1**
- Mean average rating: **4.25**; median **4.24**
- Median ratings count: **728**
- core-backend: 83 books, 81 rated, mean average rating 4.23
- foundational-se: 21 books, 21 rated, mean average rating 4.32

## Findings

### Below 4.0 average (manual look, not archive triggers)

| Book | Avg | Ratings | Note |
|---|---:|---:|---|
| Learning Spring Boot 4 (Wanderson Xesquevixos) | 3.00 | 1 | thin sample; matched `Learning Spring Boot 4: Simplify the development of production-grade applications using Java and Spring` |
| Optimizing Cloud Native Java (Benjamin J. Evans) | 3.43 | 7 | thin sample; matched `Optimizing Cloud Native Java: Practical Techniques for Improving JVM Application Performance` |
| Learning Algorithms (George T. Heineman) | 3.50 | 16 | thin sample; matched `Learning Algorithms: A Programmer's Guide to Writing Better Code` |
| Systems Analysis and Design (Alan Dennis) | 3.59 | 126 | well-sampled; matched `Systems Analysis and Design` |
| Observability Engineering (Charity Majors) | 3.71 | 338 | well-sampled; matched `Observability Engineering: Achieving Production Excellence` |
| Fundamentals of Database Systems (Ramez Elmasri) | 3.82 | 969 | well-sampled; matched `Fundamentals of Database Systems by Ramez Elmasri (2010-08-02)` |
| API Design Patterns (JJ Geewax) | 3.85 | 152 | well-sampled; matched `API Design Patterns` |
| Core Java, Volume II (Cay S. Horstmann) | 3.97 | 333 | well-sampled; matched `Core Java, Volume II--Advanced Features` |
| Computer Organization and Design (David A. Patterson) | 3.99 | 1,779 | well-sampled; matched `Computer Organization & Design: The Hardware/Software Interface` |

- Lowest well-sampled averages: **Systems Analysis and Design** 3.59 (126 ratings),
  **Observability Engineering** 3.71 (338), **Fundamentals of Database Systems** 3.82
  (969; matched a 2010 printing), **API Design Patterns** 3.85 (152), **Core Java,
  Volume II** 3.97 (333). None is low enough to archive on reputation alone; each
  remains useful in its mapped volume (or has current-edition caveats recorded in
  `BOOK_VERIFICATION.md`).
- New 2026 Spring Boot 4 titles have little or no rating history yet: **Pro Spring
  Boot 4** (0 ratings), **Learning Spring Boot 4** (3.00 from 1 rating), **Spring AI
  in Action** (4.39 from 19 ratings), **Modern Concurrency in Java** (4.30 from 14).
  Use publisher/author verification for these, not rating counts.
- **Testing Spring Boot Applications Demystified** has no Goodreads record (Leanpub
  self-published ebook, 100% complete, last updated 2026-01-07). Kept on author/publisher
  evidence; no rating signal.
- **Edition caveats in matches:** *Core Java, Volume I/II* and *Spring Security in Action*
  matched Goodreads entries whose titles carry no edition ordinal (chosen by highest
  rating count, so the score may reflect an earlier printing). *Microservices Patterns*
  matches the entry titled "Microservice Patterns" (singular). *Stratospheric* matches
  a co-author's first-listed entry. Per-record notes live in `sources/registry/book-ratings.json`.

### Thin sample (<25 ratings)

- High Performance MySQL — 4.18 from 22 ratings
- Java Persistence with Spring Data and Hibernate — 4.38 from 21 ratings
- Learning Algorithms — 3.50 from 16 ratings
- Learning Spring Boot 4 — 3.00 from 1 rating
- Modern Concurrency in Java — 4.30 from 14 ratings
- OCP Oracle Certified Professional Java SE 21 Developer Study Guide — 4.46 from 12 ratings
- Optimizing Cloud Native Java — 3.43 from 7 ratings
- Spring AI in Action — 4.39 from 19 ratings
- Stratospheric — 4.33 from 3 ratings
- The Art of Computer Programming, Volume 4B — 4.14 from 7 ratings

### Archive / watch recommendations

- **Archive candidates proposed this pass: 0.** No active in-scope book has a
  reputation or edition case strong enough to propose moving to `_Archive`; the
  earlier approved archive moves stand (`archive-applied.md`).
- **Watch:** *Spring Start Here, Second Edition* (Laurentiu Spilca, Manning, MEAP
  began June 2026, last updated October 2026, in development, ISBN 9781633433861,
  fully updated for Spring Framework 7 and Spring Boot 4). When it reaches GA, it
  supersedes the 2021 first edition; no move now.
- **Watch:** *OCP Oracle Certified Professional Java SE 25 Developer Study Guide*
  (Selikoff & Boyarsky, Wiley, February 2027, 992 pp, ISBN 9781394434275, pre-order).
  The held Java SE 21 guide stays until the Java 25 guide ships; primary docs/JEPs
  cover Java 25 differences in the meantime.

## All books

| Book | Author(s) | Ed./Year | Scope | Avg | Ratings | Flags | Evidence |
|---|---|---|---|---:|---:|---|---|
| A Philosophy of Software Design | John K. Ousterhout | 2nd / 2021 | core-backend | 4.22 | 5,063 | — | [Goodreads 39996759](https://www.goodreads.com/book/show/39996759) |
| Accelerate | Nicole Forsgren, Jez Humble, Gene Kim | 2018 | core-backend | 4.05 | 8,386 | — | [Goodreads 35747076](https://www.goodreads.com/book/show/35747076) |
| Alice and Bob Learn Application Security | Tanya Janca | 2020 | core-backend | 4.23 | 137 | — | [Goodreads 48693509](https://www.goodreads.com/book/show/48693509) |
| API Design Patterns | JJ Geewax | 2021 | core-backend | 3.85 | 152 | below_4_0 | [Goodreads 51192053](https://www.goodreads.com/book/show/51192053) |
| API Security in Action | Neil Madden | 2020 | core-backend | 4.24 | 75 | — | [Goodreads 48581321](https://www.goodreads.com/book/show/48581321) |
| Balancing Coupling in Software Design | Vlad Khononov | 2024 | core-backend | 4.41 | 70 | — | [Goodreads 56903647](https://www.goodreads.com/book/show/56903647) |
| Building Microservices | Sam Newman | 2nd / 2021 | core-backend | 4.22 | 5,295 | — | [Goodreads 22512931](https://www.goodreads.com/book/show/22512931) |
| Clean Architecture | Robert C. Martin | 2018 | core-backend | 4.21 | 7,342 | — | [Goodreads 18043011](https://www.goodreads.com/book/show/18043011) |
| Clean Code | Robert C. Martin | 2nd / 2026 | core-backend | 4.35 | 23,891 | — | [Goodreads 3735293](https://www.goodreads.com/book/show/3735293) |
| Cloud Native Patterns | Cornelia Davis | 2019 | core-backend | 4.19 | 154 | — | [Goodreads 36410104](https://www.goodreads.com/book/show/36410104) |
| Cloud Native Spring in Action | Thomas Vitale | 2023 | core-backend | 4.71 | 31 | — | [Goodreads 58271574](https://www.goodreads.com/book/show/58271574) |
| Code Complete | Steve McConnell | 2nd / 2004 | core-backend | 4.30 | 9,518 | — | [Goodreads 4845](https://www.goodreads.com/book/show/4845) |
| Continuous Delivery | Jez Humble, David Farley | 2010 | core-backend | 4.20 | 3,324 | — | [Goodreads 8686650](https://www.goodreads.com/book/show/8686650) |
| Core Java, Volume I | Cay S. Horstmann | 14th / 2026 | core-backend | 4.19 | 480 | — | [Goodreads 11876493](https://www.goodreads.com/book/show/11876493) |
| Core Java, Volume II | Cay S. Horstmann | 14th / 2026 | core-backend | 3.97 | 333 | below_4_0 | [Goodreads 81854](https://www.goodreads.com/book/show/81854) |
| Database Internals | Alex Petrov | 2019 | core-backend | 4.27 | 612 | — | [Goodreads 44647144](https://www.goodreads.com/book/show/44647144) |
| Design Patterns | Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides | 1995 | core-backend | 4.20 | 12,069 | — | [Goodreads 85009](https://www.goodreads.com/book/show/85009) |
| Designing Data-Intensive Applications | Martin Kleppmann, Chris Riccomini | 2nd / 2026 | core-backend | 4.69 | 11,543 | — | [Goodreads 23463279](https://www.goodreads.com/book/show/23463279) |
| Designing Secure Software | Loren Kohnfelder | 2022 | core-backend | 4.13 | 38 | — | [Goodreads 58877754](https://www.goodreads.com/book/show/58877754) |
| Designing Web APIs | Brenda Jin, Saurabh Sahni, Amir Shevat | 2018 | core-backend | 4.05 | 204 | — | [Goodreads 38396693](https://www.goodreads.com/book/show/38396693) |
| Dive Into Design Patterns | Alexander Shvets | 2021 | core-backend | 4.64 | 791 | — | [Goodreads 43125355](https://www.goodreads.com/book/show/43125355) |
| Docker Deep Dive | Nigel Poulton | 2025 | core-backend | 4.23 | 859 | — | [Goodreads 58670326](https://www.goodreads.com/book/show/58670326) |
| Domain-Driven Design | Eric Evans | 2004 | core-backend | 4.15 | 5,929 | — | [Goodreads 179133](https://www.goodreads.com/book/show/179133) |
| Effective Java | Joshua Bloch | 3rd / 2018 | core-backend | 4.51 | 8,116 | — | [Goodreads 34927404](https://www.goodreads.com/book/show/34927404) |
| Effective Software Testing | Maurício Aniche | 2022 | core-backend | 4.01 | 103 | — | [Goodreads 59796908](https://www.goodreads.com/book/show/59796908) |
| Elasticsearch in Action | Madhusudhan Konda | 2nd / 2023 | core-backend | 4.11 | 35 | — | [Goodreads 59365341](https://www.goodreads.com/book/show/59365341) |
| Enterprise Integration Patterns | Gregor Hohpe, Bobby Woolf | 2003 | core-backend | 4.12 | 1,557 | — | [Goodreads 85012](https://www.goodreads.com/book/show/85012) |
| Fundamentals of Database Systems | Ramez Elmasri, Shamkant B. Navathe | 7th / 2016 | core-backend | 3.82 | 969 | below_4_0 | [Goodreads 129084954](https://www.goodreads.com/book/show/129084954) |
| Fundamentals of Software Architecture | Mark Richards, Neal Ford | 2nd / 2025 | core-backend | 4.22 | 2,448 | — | [Goodreads 44144493](https://www.goodreads.com/book/show/44144493) |
| Growing Object-Oriented Software, Guided by Tests | Steve Freeman, Nat Pryce | 2009 | core-backend | 4.19 | 2,468 | — | [Goodreads 4268826](https://www.goodreads.com/book/show/4268826) |
| Head First Design Patterns | Eric Freeman, Elisabeth Robson | 2nd / 2021 | core-backend | 4.30 | 9,109 | — | [Goodreads 58128](https://www.goodreads.com/book/show/58128) |
| Head First Java | Kathy Sierra, Bert Bates, Trisha Gee | 3rd / 2022 | core-backend | 4.24 | 4,277 | — | [Goodreads 231262](https://www.goodreads.com/book/show/231262) |
| High Performance MySQL | Silvia Botros, Jeremy Tinley | 4th / 2021 | core-backend | 4.18 | 22 | thin_sample | [Goodreads 59700215](https://www.goodreads.com/book/show/59700215) |
| High-Performance Java Persistence | Vlad Mihalcea | 2020 | core-backend | 4.47 | 119 | — | [Goodreads 29482066](https://www.goodreads.com/book/show/29482066) |
| Implementing Domain-Driven Design | Vaughn Vernon | 2013 | core-backend | 4.05 | 1,319 | — | [Goodreads 15756865](https://www.goodreads.com/book/show/15756865) |
| Infrastructure as Code | Kief Morris | 3rd / 2025 | core-backend | 4.15 | 424 | — | [Goodreads 26544394](https://www.goodreads.com/book/show/26544394) |
| Java Concurrency in Practice | Brian Goetz, Tim Peierls, Joshua Bloch, Joseph Bowbeer, David Holmes, Doug Lea | 2006 | core-backend | 4.48 | 2,927 | — | [Goodreads 127932](https://www.goodreads.com/book/show/127932) |
| Java Performance | Scott Oaks | 2nd / 2020 | core-backend | 4.39 | 322 | — | [Goodreads 18774645](https://www.goodreads.com/book/show/18774645) |
| Java Persistence with Spring Data and Hibernate | Catalin Tudose | 2023 | core-backend | 4.38 | 21 | thin_sample | [Goodreads 60071005](https://www.goodreads.com/book/show/60071005) |
| Just Use Postgres | Denis Magda | 2026 | core-backend | 4.61 | 28 | — | [Goodreads 239904612](https://www.goodreads.com/book/show/239904612) |
| Kafka | Gwen Shapira, Todd Palino, Rajini Sivaram, Krit Petty | 2nd / 2021 | core-backend | 4.21 | 113 | — | [Goodreads 59587771](https://www.goodreads.com/book/show/59587771) |
| Kubernetes in Action | Marko Lukša, Kevin Conner | 2nd / 2024 | core-backend | 4.58 | 702 | — | [Goodreads 34013922](https://www.goodreads.com/book/show/34013922) |
| Learning Domain-Driven Design | Vladik Khononov | 2021 | core-backend | 4.43 | 827 | — | [Goodreads 57573212](https://www.goodreads.com/book/show/57573212) |
| Learning Spring Boot 4 | Wanderson Xesquevixos, Ranga Rao Karanam, Magnus Larsson, Greg L. Turnquist | 4th / 2026 | core-backend | 3.00 | 1 | thin_sample, below_4_0 | [Goodreads 251100425](https://www.goodreads.com/book/show/251100425) |
| Mastering Kafka Streams and ksqlDB | Mitch Seymour | 2021 | core-backend | 4.15 | 39 | — | [Goodreads 55182020](https://www.goodreads.com/book/show/55182020) |
| Microservices Patterns | Chris Richardson | 2019 | core-backend | 4.24 | 723 | — | [Goodreads 34372564](https://www.goodreads.com/book/show/34372564) |
| Modern Concurrency in Java | A N M Bazlur Rahman | 2025 | core-backend | 4.30 | 14 | thin_sample | [Goodreads 228722374](https://www.goodreads.com/book/show/228722374) |
| Modern Software Engineering | David Farley | 2021 | core-backend | 4.13 | 1,270 | — | [Goodreads 57345270](https://www.goodreads.com/book/show/57345270) |
| Monolith to Microservices | Sam Newman | 2019 | core-backend | 4.29 | 1,119 | — | [Goodreads 44144499](https://www.goodreads.com/book/show/44144499) |
| OAuth 2 in Action | Justin Richer, Antonio Sanso | 2017 | core-backend | 4.24 | 182 | — | [Goodreads 30102872](https://www.goodreads.com/book/show/30102872) |
| Observability Engineering | Charity Majors, Liz Fong-Jones, George Miranda | 2nd / 2024 | core-backend | 3.71 | 338 | below_4_0 | [Goodreads 59039072](https://www.goodreads.com/book/show/59039072) |
| OCP Oracle Certified Professional Java SE 21 Developer Study Guide | Jeanne Boyarsky, Scott Selikoff | 2024 | core-backend | 4.46 | 12 | thin_sample | [Goodreads 209932601](https://www.goodreads.com/book/show/209932601) |
| Optimizing Cloud Native Java | Benjamin J. Evans, James Gough | 2nd / 2024 | core-backend | 3.43 | 7 | thin_sample, below_4_0 | [Goodreads 210408984](https://www.goodreads.com/book/show/210408984) |
| Patterns of Enterprise Application Architecture | Martin Fowler | 2003 | core-backend | 4.12 | 3,904 | — | [Goodreads 70156](https://www.goodreads.com/book/show/70156) |
| PostgreSQL 14 Internals | Egor Rogov | 2023 | core-backend | 4.59 | 29 | — | [Goodreads 126571502](https://www.goodreads.com/book/show/126571502) |
| Pro Git | Scott Chacon, Ben Straub | 2nd / 2014 | core-backend | 4.18 | 3,432 | — | [Goodreads 6518085](https://www.goodreads.com/book/show/6518085) |
| Pro Spring Boot 4 | Felipe Gutierrez, DaShaun Carter | 4th / 2026 | core-backend | 0.00 | 0 | no_ratings | [Goodreads 247612169](https://www.goodreads.com/book/show/247612169) |
| Real-World Bug Hunting | Peter Yaworski | 2019 | core-backend | 4.23 | 157 | — | [Goodreads 35545851](https://www.goodreads.com/book/show/35545851) |
| Refactoring | Martin Fowler | 2nd / 2019 | core-backend | 4.24 | 8,898 | — | [Goodreads 44936](https://www.goodreads.com/book/show/44936) |
| Refactoring to Patterns | Joshua Kerievsky | 2004 | core-backend | 4.05 | 1,440 | — | [Goodreads 85041](https://www.goodreads.com/book/show/85041) |
| Release It! | Michael T. Nygard | 2nd / 2018 | core-backend | 4.25 | 3,287 | — | [Goodreads 1069827](https://www.goodreads.com/book/show/1069827) |
| Relevant Search | Doug Turnbull, John Berryman | 2016 | core-backend | 4.21 | 112 | — | [Goodreads 28328882](https://www.goodreads.com/book/show/28328882) |
| Securing DevOps | Julien Vehent | 2018 | core-backend | 4.37 | 82 | — | [Goodreads 34695178](https://www.goodreads.com/book/show/34695178) |
| Site Reliability Engineering | Betsy Beyer, Chris Jones, Christof Leng, Niall Richard Murphy | 2nd / 2026 | core-backend | 4.21 | 2,984 | — | [Goodreads 27968891](https://www.goodreads.com/book/show/27968891) |
| Software Architecture The Hard Parts Modern Trade-Off Analyses for Distributed Architectures | Neal Ford, Mark Richards, Pramod Sadalage etc. | 1st / 2022 | core-backend | 4.24 | 955 | — | [Goodreads 58153482](https://www.goodreads.com/book/show/58153482) |
| Software Engineering at Google Lessons Learned from Programming Over Time | Titus Winters, Tom Manshreck, Hyrum Wright | 1st / 2020 | core-backend | 4.19 | 2,062 | — | [Goodreads 48816586](https://www.goodreads.com/book/show/48816586) |
| Spring AI in Action | Craig Walls | 2026 | core-backend | 4.39 | 19 | thin_sample | [Goodreads 239293068](https://www.goodreads.com/book/show/239293068) |
| Spring Security in Action | Laurenţiu Spilcă | 2nd / 2024 | core-backend | 4.52 | 50 | — | [Goodreads 52962218](https://www.goodreads.com/book/show/52962218) |
| Spring Start Here | Laurentiu Spilca | 2021 | core-backend | 4.62 | 186 | — | [Goodreads 58127259](https://www.goodreads.com/book/show/58127259) |
| SQL Antipatterns, Volume 1 | Bill Karwin | 2022 | core-backend | 4.02 | 564 | — | [Goodreads 63095451](https://www.goodreads.com/book/show/63095451) |
| SQL Performance Explained | Markus Winand | 2012 | core-backend | 4.41 | 363 | — | [Goodreads 17225810](https://www.goodreads.com/book/show/17225810) |
| Stratospheric | Tom Hombergs, Björn Wilmsmann, Philip Riecks | 2021 | core-backend | 4.33 | 3 | thin_sample | [Goodreads 59718631](https://www.goodreads.com/book/show/59718631) |
| Systems Analysis and Design | Alan Dennis, Barbara Haley Wixom, David Tegarden | 6th / 2021 | core-backend | 3.59 | 126 | below_4_0 | [Goodreads 7113051](https://www.goodreads.com/book/show/7113051) |
| Terraform Up & Running | Yevgeniy Brikman | 3rd / 2022 | core-backend | 4.24 | 1,032 | — | [Goodreads 62683905](https://www.goodreads.com/book/show/62683905) |
| Test-Driven Development | Kent Beck | 2003 | core-backend | 4.10 | 4,429 | — | [Goodreads 387190](https://www.goodreads.com/book/show/387190) |
| Testing Spring Boot Applications Demystified | Philip Riecks | 2023 | core-backend | n/a | n/a | no_goodreads_match | [Leanpub](https://leanpub.com/testing-spring-boot-applications-demystified) (no Goodreads match) |
| The DevOps Handbook | Gene Kim, Jez Humble, Patrick Debois, John Willis | 2nd / 2021 | core-backend | 4.29 | 6,024 | — | [Goodreads 26083308](https://www.goodreads.com/book/show/26083308) |
| The Phoenix Project | Gene Kim, Kevin Behr, George Spafford | 5th / 2018 | core-backend | 4.25 | 51,723 | — | [Goodreads 17255186](https://www.goodreads.com/book/show/17255186) |
| The Pragmatic Programmer | Dave Thomas, Andy Hunt | 20th / 2020 | core-backend | 4.33 | 24,718 | — | [Goodreads 4099](https://www.goodreads.com/book/show/4099) |
| Troubleshooting Java | Laurențiu Spilcǎ | 2nd / 2026 | core-backend | 4.17 | 42 | — | [Goodreads 60785857](https://www.goodreads.com/book/show/60785857) |
| Understanding Distributed Systems | Roberto Vitillo | 2nd / 2022 | core-backend | 4.36 | 568 | — | [Goodreads 56977420](https://www.goodreads.com/book/show/56977420) |
| Unit Testing | Vladimir Khorikov | 2020 | core-backend | 4.56 | 634 | — | [Goodreads 48927138](https://www.goodreads.com/book/show/48927138) |
| Working Effectively with Legacy Code | Michael C. Feathers | 2005 | core-backend | 4.14 | 4,698 | — | [Goodreads 150042939](https://www.goodreads.com/book/show/150042939) |
| Competitive Programming 4 | Steven Halim, Felix Halim, Suhendry Effendy | 2020 | foundational-se | 4.83 | 42 | — | [Goodreads 54698010](https://www.goodreads.com/book/show/54698010) |
| Compilers | Alfred V. Aho, Monica S. Lam, Ravi Sethi, Jeffrey D. Ullman | 2nd / 2023 | foundational-se | 4.10 | 3,031 | — | [Goodreads 703102](https://www.goodreads.com/book/show/703102) |
| Computer Architecture | John L. Hennessy, David A. Patterson | 7th / 2027 | foundational-se | 4.13 | 1,135 | — | [Goodreads 70135](https://www.goodreads.com/book/show/70135) |
| Computer Networking | James F. Kurose, Keith W. Ross | 9th / 2026 | foundational-se | 4.09 | 2,293 | — | [Goodreads 83847](https://www.goodreads.com/book/show/83847) |
| Computer Organization and Design | David A. Patterson, John L. Hennessy | 2021 | foundational-se | 3.99 | 1,779 | below_4_0 | [Goodreads 83895](https://www.goodreads.com/book/show/83895) |
| Computer Systems | Randal E. Bryant, David R. O’Hallaron | 3rd / 2016 | foundational-se | 4.47 | 1,174 | — | [Goodreads 829182](https://www.goodreads.com/book/show/829182) |
| Crafting Interpreters | Robert Nystrom | 2020 | foundational-se | 4.69 | 500 | — | [Goodreads 58661468](https://www.goodreads.com/book/show/58661468) |
| Guide to Competitive Programming | Antti Laaksonen | 3rd / 2024 | foundational-se | 4.22 | 72 | — | [Goodreads 36881945](https://www.goodreads.com/book/show/36881945) |
| How Linux Works | Brian Ward | 3rd / 2021 | foundational-se | 4.17 | 1,279 | — | [Goodreads 514432](https://www.goodreads.com/book/show/514432) |
| Introduction to Algorithms | Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest, Clifford Stein | 4th / 2022 | foundational-se | 4.35 | 9,419 | — | [Goodreads 108986](https://www.goodreads.com/book/show/108986) |
| Learning Algorithms | George T. Heineman | 2021 | foundational-se | 3.50 | 16 | thin_sample, below_4_0 | [Goodreads 59018209](https://www.goodreads.com/book/show/59018209) |
| Modern Operating Systems | Andrew S. Tanenbaum, Herbert Bos | 5th / 2023 | foundational-se | 4.15 | 2,232 | — | [Goodreads 166195](https://www.goodreads.com/book/show/166195) |
| Operating Systems | Remzi H. Arpaci-Dusseau, Andrea C. Arpaci-Dusseau | 2023 | foundational-se | 4.70 | 950 | — | [Goodreads 17374825](https://www.goodreads.com/book/show/17374825) |
| Structure and Interpretation of Computer Programs | Harold Abelson, Gerald Jay Sussman, Julie Sussman | 2nd / 1996 | foundational-se | 4.47 | 4,883 | — | [Goodreads 43713](https://www.goodreads.com/book/show/43713) |
| The Art of Computer Programming, Volume 1 | Donald E. Knuth | 3rd / 1997 | foundational-se | 4.38 | 1,902 | — | [Goodreads 112247](https://www.goodreads.com/book/show/112247) |
| The Art of Computer Programming, Volume 2 | Donald E. Knuth | 3rd / 1998 | foundational-se | 4.43 | 526 | — | [Goodreads 112246](https://www.goodreads.com/book/show/112246) |
| The Art of Computer Programming, Volume 3 | Donald E. Knuth | 2nd / 1998 | foundational-se | 4.42 | 510 | — | [Goodreads 363999](https://www.goodreads.com/book/show/363999) |
| The Art of Computer Programming, Volume 4A | Donald E. Knuth | 2011 | foundational-se | 4.53 | 92 | — | [Goodreads 9412211](https://www.goodreads.com/book/show/9412211) |
| The Art of Computer Programming, Volume 4B | Donald E. Knuth | 2023 | foundational-se | 4.14 | 7 | thin_sample | [Goodreads 35187732](https://www.goodreads.com/book/show/35187732) |
| The Linux Command Line | William Shotts | 3rd / 2026 | foundational-se | 4.38 | 1,796 | — | [Goodreads 11724436](https://www.goodreads.com/book/show/11724436) |
| The Linux Programming Interface | Michael Kerrisk | 2010 | foundational-se | 4.63 | 734 | — | [Goodreads 7672214](https://www.goodreads.com/book/show/7672214) |

All records carry `verified_at: 2026-12-21` in `sources/registry/book-ratings.json`.

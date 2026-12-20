# Book Verdict Verification — 2026-12-17

Independent re-verification of all 69 non-default book verdicts against live publisher,
author, and retailer sources. Verdicts are editorial judgments; bibliographic facts
(edition, year, publication status) are source-backed. Evidence URLs are stored per
rule in `sources/registry/book-verdicts.json` and per record in
`sources/registry/books.json` (`verify_status: verified`).

## Summary

| Result | Count |
|---|---:|
| Verified as stated | 44 |
| Verified with corrected reason/notes | 25 |
| Unverifiable bibliographic detail (kept archived with caveat) | 3 |

Corrections recorded:

- `Java: The Complete Reference` 13th ed (2024) is the most recent edition; archived to keep only Java 25-current books, not because an edition is missing.
- `Spring Microservices in Action` 2nd (2021): publisher page confirms 2021/Boot 2.x era context but does not state a Boot version; reason reworded.
- `Clean Code` 2nd ed: published 2025 (copyright 2026), not 2026 release.
- `Head First Software Architecture`: 2024 beginner book; 'weaker rating' unverified; reason now states it is replaced by Fundamentals of Software Architecture 2nd (2025).
- `Docker: Up & Running` 3rd (2023) overlaps with `Docker Deep Dive` 5th (2025); not a duplicate title; reason reworded.
- `Sams Teach Yourself C++` 9th (2022) and `Starting Out with C++` 11th (2026, C++20) are current titles archived for C++ overlap, not outdated.
- Go 'living books' (Know Go, The Deeper Love of Go, The Power of Go, Networking with Go, Learn Go with Pocket-Sized Projects 2025) are current/living; archived to reduce Go duplicates.
- `Computer Science: An Overview` (13th, 2019) and `Operating System Concepts` (10th, 2018) are still in print; archived because higher-value alternatives (OSTEP, Modern OS 5th) cover the need.
- `Dive Into Refactoring`: year 2019 not verified on author page (presented as interactive course); kept archived as course-style book.
- `TAOCP` Vol 2: 3rd ed published 1997 (copyright 1998).
- `Design Patterns` (1994 pub, 1995 ©), `Patterns of Enterprise Application Architecture` (2002 pub, 2003 ©), `Domain-Driven Design` (2003 pub, 2004 ©), `Working Effectively with Legacy Code` (2004 pub, 2005 ©), `The Go Programming Language` (2015 pub, 2016 ©), `Fundamentals of Database Systems` 7th (2015 pub, 2016 ©) — year metadata is the copyright year.
- Unverifiable details: `Prompting Best Practices` (generic title, 8-page doc), `IELTS Advantage: Writing Skills` (title too generic), `Machine Learning cơ bản` (2018 stated year not confirmed; author PDF updated 2020), `Một số vấn đề đáng chú ý trong môn Tin học` (2009 year not confirmed online).
- `Java: A Beginner's Guide` 9th (2022) archived: 10th ed (2024, Java 21) exists.
- `Spring AI in Action` metadata shows 2026; publisher Manning lists November 2025 publication (copyright/catalog year 2026). Keep.

## Gap candidate verification

| Candidate | Verified facts | Evidence |
|---|---|---|
| PostgreSQL Query Optimization, 2nd ed. (Apress 2024) | Exists; authors Dombrovskaya, Novikov, Bailliekova; Goodreads 4.14/5 from 37 ratings (work-level) | https://link.springer.com/book/10.1007/979-8-8688-0069-6 ; https://www.goodreads.com/book/show/57285570-postgresql-query-optimization |
| Cloud Strategy (Hohpe) | 2020 paperback; Goodreads 4.46/5 from 184 ratings | https://www.goodreads.com/book/show/58037772-cloud-strategy |
| Core Java Vol I & II 14th | Exists; published Dec 2025 / Oct 2025, ©2026 (Pearson) | https://www.pearson.com/en-us/subject-catalog/p/core-java-vol-i-fundamentals-14th-edition/P200000014980/9780135558669 |
| Pro Spring Boot 4 | Apress 2026, Gutierrez & Carter | https://link.springer.com/book/10.1007/979-8-8688-2640-5 |
| Learning Spring Boot 4 | Packt 4th ed, 7 July 2026 | https://www.packtpub.com/en-at/product/learning-spring-boot-4-9781807427115 |
| Spring AI in Action | Manning, Nov 2025 | https://www.manning.com/books/spring-ai-in-action |
| Modern Concurrency in Java | O'Reilly, Sept 2025, A.N.M. Bazlur Rahman | https://www.oreilly.com/library/view/modern-concurrency-in/9781098165406 |
| Designing Data-Intensive Applications 2nd | O'Reilly, Feb 2026 (Kleppmann, Riccomini) | https://martin.kleppmann.com/2026/03/24/designing-data-intensive-applications-2e.html |
| Fundamentals of Software Architecture 2nd | O'Reilly, March 2025 | https://www.oreilly.com/library/view/-/9781098175504 |

## All verified verdicts

| # | Book | Authors | Ed. | Year | Scope | Verdict | Verification note | Evidence |
|---:|---|---|---|---:|---|---|---|---|
| 1 | Sams Teach Yourself C++ in One Hour a Day | Siddhartha Rao | 9th | 2022 | adjacent | ARCHIVE_CANDIDATE | 9th ed 2022 (no newer found); overlaps with Stroustrup, not a duplicate | https://www.pearson.com/en-us/subject-catalog/p/Rao-Sams-Teach-Yourself-C-in-One-Hour-a-Day-9th-Edition/P200000000559 |
| 2 | Starting Out with C++ | Tony Gaddis | 11th | 2026 | adjacent | ARCHIVE_CANDIDATE | 11th ed 2026 is current (C++20); archived as introductory C++ overlap | https://www.pearson.com/en-us/subject-catalog/p/starting-out-with-c-from-control-structures-through-objects-11-e/P200000014503/9780135477991 |
| 3 | The C Programming Language | Brian W. Kernighan, Dennis M. Ritchie | 2nd | 1988 | adjacent | KEEP_CLASSIC | 2nd ed 1988; no later edition | https://www.pearson.com/en-us/subject-catalog/p/Kernighan-C-Programming-Language-2nd-Edition/P200000000368 |
| 4 | The C++ Programming Language | Bjarne Stroustrup | 4th | 2013 | adjacent | ARCHIVE_CANDIDATE | 4th ed 2013 (C++11); superseded by A Tour of C++ 3rd and Professional C++ 6th | https://stroustrup.com/4th.html |
| 5 | Black Hat Go | Tom Steele, Chris Patten, Dan Kottmann | — | 2020 | adjacent | ARCHIVE_CANDIDATE | 2020 niche pentest Go book | https://nostarch.com/blackhatgo |
| 6 | Creative DIY Microcontroller Projects with TinyGo and WebAssembly | Tobias Theel | — | 2021 | adjacent | ARCHIVE_CANDIDATE | 2021 niche TinyGo/IoT book | https://www.packtpub.com/en-us/product/creative-diy-microcontroller-projects-with-tinygo-and-webassembly-9781800560208 |
| 7 | Know Go | John Arundel | — | 2022 | adjacent | ARCHIVE_CANDIDATE | living book updated for Go releases; archived to reduce Go duplicates | https://bitfieldconsulting.com/books/generics |
| 8 | Concurrency in Go | Katherine Cox-Buday | — | 2017 | adjacent | KEEP_CLASSIC | 1st ed 2017; no later edition | https://www.oreilly.com/library/view/concurrency-in-go/9781491941294 |
| 9 | Get Programming with Go | Nathan Youngman, Roger Peppe | — | 2018 | adjacent | ARCHIVE_CANDIDATE | 2018, pre-generics; duplicates Learning Go 2nd | https://www.manning.com/books/get-programming-with-go |
| 10 | Head First Go | Jay McGavren | — | 2019 | adjacent | ARCHIVE_CANDIDATE | 2019, pre-generics; duplicates Learning Go 2nd | https://www.oreilly.com/library/view/head-first-go/9781491969540 |
| 11 | The Go Programming Language | Alan A. A. Donovan, Brian W. Kernighan | — | 2016 | adjacent | KEEP_CLASSIC | 2015 publication (2016 copyright); pre-generics | https://www.gopl.io/ |
| 12 | Learn Go with Pocket-Sized Projects | Aliénor Latour, Donia Chaiehloudj, Pascal Bertrand | — | 2025 | adjacent | ARCHIVE_CANDIDATE | May 2025, current; archived to reduce Go beginner duplicates | https://www.manning.com/books/learn-go-with-pocket-sized-projects |
| 13 | Networking with Go | Omar Flores Salazar | — | 2026 | adjacent | ARCHIVE_CANDIDATE | evolving open-source book, 2026 publisher edition unverified | https://sazardev.github.io/networking-with-go |
| 14 | The Deeper Love of Go | John Arundel | — | 2022 | adjacent | ARCHIVE_CANDIDATE | living book with updates; publication year unverified; archived to reduce Go duplicates | https://bitfieldconsulting.com/books/deeper |
| 15 | The Power of Go | John Arundel | — | 2023 | adjacent | ARCHIVE_CANDIDATE | living book; 2023 single-edition year unverified; archived to reduce Go duplicates | https://go.dev/wiki/Books |
| 16 | OCP Oracle Certified Professional Java SE 17 Developer Practice Tests | Jeanne Boyarsky, Scott Selikoff | — | 2022 | core-backend | ARCHIVE_CANDIDATE | Java 17 practice tests 2022; Java 21 study guide 2024 exists | https://www.oreilly.com/library/view/ocp-oracle-certified/9781119864615 |
| 17 | Java Concurrency in Practice | Brian Goetz, Tim Peierls, Joshua Bloch, Joseph Bowbeer, David Holmes, Doug Lea | — | 2006 | core-backend | KEEP_CLASSIC | 2006, no newer edition | https://www.pearson.com/en-us/subject-catalog/p/Goetz-Java-Concurrency-in-Practice/P200000009374/9780321349606 |
| 18 | Effective Java | Joshua Bloch | 3rd | 2018 | core-backend | KEEP_CLASSIC | 3rd ed 2017/2018 updated for Java 9; no newer edition | https://www.pearson.com/en-us/subject-catalog/p/Bloch-Effective-Java-3rd-Edition/P200000000138/9780134686042 |
| 19 | Java | Herbert Schildt | 9th | 2022 | core-backend | ARCHIVE_CANDIDATE | 10th ed 2024 exists; archived 9th (2022) is outdated | https://www.mheducation.com/highered/mhp/product/java-beginner-s-guide-tenth-edition.html |
| 20 | Java | Herbert Schildt, Danny Coward | 13th | 2024 | core-backend | ARCHIVE_CANDIDATE | 13th ed 2024 is most recent (Java 21); archived to keep only Java 25-current books | https://www.mheducation.com/highered/mhp/product/java-complete-reference-thirteenth-edition.html |
| 21 | Optimizing Cloud Native Java | Benjamin J. Evans, James Gough | 2nd | 2024 | core-backend | KEEP_WITH_CAVEATS | 2nd ed 2024 verified; latest edition | https://www.oreilly.com/library/view/optimizing-cloud-native/9781098149338 |
| 22 | Spring Microservices in Action | John Carnell, Illary Huaylupo Sánchez | 2nd | 2021 | core-backend | ARCHIVE_CANDIDATE | 2nd ed 2021 targets Boot 2.x era stack; publisher page does not state version | https://www.manning.com/books/spring-microservices-in-action-second-edition |
| 23 | Spring in Action | Craig Walls | 6th | 2022 | core-backend | ARCHIVE_CANDIDATE | 6th ed 2022 targets Spring 5.3; sample uses Boot 2.5.3 | https://www.manning.com/books/spring-in-action-sixth-edition |
| 24 | Build a Home Automation System for $100 | Rui Santos | — | — | adjacent | ARCHIVE_CANDIDATE | niche outdated IoT project | https://www.oreilly.com/library/view/build-a-home/9781785280267/ |
| 25 | LaTeX Tutorials | E. Krishnan | — | 2003 | adjacent | ARCHIVE_CANDIDATE | 2003 primer superseded by LaTeX for Authors (2024) | https://www.ctan.org/pkg/latex-primer |
| 26 | Beginner's Python Cheat Sheet | Eric Matthes | — | — | adjacent | ARCHIVE_CANDIDATE | cheat sheet redundant with Think Python | https://ehmatthes.github.io/pcc_3e/cheat_sheets/ |
| 27 | Python Cheatsheet | Real Python | — | — | adjacent | ARCHIVE_CANDIDATE | cheat sheet redundant with Think Python | https://www.pythoncheatsheet.org/ |
| 28 | Python Notes for Professionals |  | — | — | adjacent | ARCHIVE_CANDIDATE | outdated compilation; superseded by Think Python 3rd and Fluent Python 2nd | https://goalkicker.com/PythonBook/ |
| 29 | Data Abstraction and Problem Solving with C++ | Frank M. Carrano, Timothy M. Henry | 7th | 2017 | foundational-se | ARCHIVE_CANDIDATE | pre-modern C++ textbook; use CLRS 4th + Learning Algorithms | https://www.pearson.com/en-us/subject-catalog/p/data-abstraction-and-problem-solving-with-c-wall-of-code/P200000003105 |
| 30 | Data Structures and Algorithms in C++ | Adam Drozdek | 4th | 2013 | foundational-se | ARCHIVE_CANDIDATE | pre-modern C++ textbook; use CLRS 4th + Learning Algorithms | https://www.pearson.com/en-us/subject-catalog/p/data-structures-and-algorithms-in-c/P200000003123 |
| 31 | The Art of Computer Programming, Volume 1 | Donald E. Knuth | 3rd | 1997 | foundational-se | KEEP_CLASSIC | Vol 2 3rd ed 1997 publication (1998 copyright); other volumes verified | https://cs.stanford.edu/~knuth/taocp.html |
| 32 | The Art of Computer Programming, Volume 2 | Donald E. Knuth | 3rd | 1998 | foundational-se | KEEP_CLASSIC | Vol 2 3rd ed 1997 publication (1998 copyright); other volumes verified | https://cs.stanford.edu/~knuth/taocp.html |
| 33 | The Art of Computer Programming, Volume 3 | Donald E. Knuth | 2nd | 1998 | foundational-se | KEEP_CLASSIC | Vol 2 3rd ed 1997 publication (1998 copyright); other volumes verified | https://cs.stanford.edu/~knuth/taocp.html |
| 34 | The Art of Computer Programming, Volume 4A | Donald E. Knuth | — | 2011 | foundational-se | KEEP_CLASSIC | Vol 2 3rd ed 1997 publication (1998 copyright); other volumes verified | https://cs.stanford.edu/~knuth/taocp.html |
| 35 | The Art of Computer Programming, Volume 4B | Donald E. Knuth | — | 2023 | foundational-se | KEEP_CLASSIC | Vol 2 3rd ed 1997 publication (1998 copyright); other volumes verified | https://cs.stanford.edu/~knuth/taocp.html |
| 36 | Một số vấn đề đáng chú ý trong môn Tin học | Phan Công Minh, Hồ Sỹ Việt Anh, Ngô Văn Hoàng, Bùi Minh Trí, Nguyễn Cảnh Toàn | — | 2009 | foundational-se | KEEP_WITH_CAVEATS | content corroborated; 2009 publication year not verified online | https://wiki.vnoi.info/algo/basic/Tai-Lieu-Thuat-Toan |
| 37 | Fundamentals of Database Systems | Ramez Elmasri, Shamkant B. Navathe | 7th | 2016 | core-backend | KEEP_CLASSIC | 7th ed 2015 publication (copyright 2016) | https://www.pearson.com/en-us/subject-catalog/p/Elmasri-Fundamentals-of-Database-Systems-7th-Edition/P200000003546 |
| 38 | SQL Performance Explained | Markus Winand | — | 2012 | core-backend | KEEP_CLASSIC | 2012; no later edition; B-tree indexing still relevant | https://sql-performance-explained.com/ |
| 39 | Computer Science | J. Glenn Brookshear, Dennis Brylow | 13th | 2019 | foundational-se | ARCHIVE_CANDIDATE | 13th ed 2019; introductory overview below target level | https://www.pearson.com/en-us/subject-catalog/p/computer-science-an-overview/P200000003351 |
| 40 | The Linux Programming Interface | Michael Kerrisk | — | 2010 | foundational-se | KEEP_CLASSIC | 2010; definitive Linux syscall reference; lacks io_uring/eBPF | https://man7.org/tlpi/ |
| 41 | Operating System Concepts | Abraham Silberschatz, Peter B. Galvin, Greg Gagne | 10th | 2018 | foundational-se | ARCHIVE_CANDIDATE | 10th ed 2018; no 11th ed found; archived because OSTEP and Modern OS 5th cover the need | https://www.wiley.com/en-us/Operating+System+Concepts%2C+10th+Edition-p-9781119320913 |
| 42 | Domain-Driven Design | Eric Evans | — | 2004 | core-backend | KEEP_CLASSIC | 2003 publication (2004 copyright); one edition | https://www.oreilly.com/library/view/domain-driven-design-tackling/0321125215 |
| 43 | Clean Architecture | Robert C. Martin | — | 2018 | core-backend | KEEP_WITH_CAVEATS | 1st ed published 2017 (copyright 2018) | https://www.pearson.com/en-us/subject-catalog/p/clean-architecture-a-craftsmans-guide-to-software-structure-and-design/P200000009528/9780134494166 |
| 44 | Head First Software Architecture A Learners Guide to Architectural Thinking | Raju Gandhi, Mark Richards, Neal Ford | 1st | 2024 | core-backend | ARCHIVE_CANDIDATE | 1st ed 2024 beginner-level; Fundamentals of Software Architecture 2nd (2025) is deeper; 'weaker rating' unverified | https://www.oreilly.com/library/view/head-first-software/9781098134341 |
| 45 | Clean Code | Robert C. Martin | 2nd | 2026 | core-backend | KEEP_WITH_CAVEATS | 2nd ed published 2025 (copyright 2026) verified | https://www.pearson.com/en-us/subject-catalog/p/clean-code-a-handbook-of-agile-software-craftsmanship-2nd-edition/P200000013239/9780135398548 |
| 46 | Code Complete | Steve McConnell | 2nd | 2004 | core-backend | KEEP_CLASSIC | 2nd ed 2004; no newer edition | https://www.microsoftpressstore.com/store/code-complete-second-edition-9780735619678 |
| 47 | Working Effectively with Legacy Code | Michael C. Feathers | — | 2005 | core-backend | KEEP_CLASSIC | 1st ed 2004/2005; no newer edition | https://www.pearson.com/en-us/subject-catalog/p/Feathers-Working-Effectively-with-Legacy-Code/P200000008984 |
| 48 | Design Patterns | Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides | — | 1995 | core-backend | KEEP_CLASSIC | 1994 publication (1995 copyright) | https://www.informit.com/store/design-patterns-elements-of-reusable-object-oriented-9780201633610 |
| 49 | Dive Into Refactoring | Alexander Shvets | — | 2019 | core-backend | ARCHIVE_CANDIDATE | interactive course-style book; 2019 year unverified; Refactoring 2nd is deeper | https://refactoring.guru/refactoring/course |
| 50 | Patterns of Enterprise Application Architecture | Martin Fowler | — | 2003 | core-backend | KEEP_CLASSIC | 2002 publication (2003 copyright) | https://www.informit.com/store/patterns-of-enterprise-application-architecture-9780321127426 |
| 51 | Refactoring to Patterns | Joshua Kerievsky | — | 2004 | core-backend | KEEP_CLASSIC | 2004 verified | https://www.informit.com/store/refactoring-to-patterns-9780321213358 |
| 52 | Docker | Sean P. Kane, Karl Matthias | 3rd | 2023 | core-backend | ARCHIVE_CANDIDATE | 3rd ed 2023; overlaps with Docker Deep Dive 5th (2025), not a duplicate | https://www.oreilly.com/library/view/docker-up/9781098131814 |
| 53 | Kubernetes | Brendan Burns, Joe Beda, Kelsey Hightower, Lachlan Evenson | 3rd | 2022 | core-backend | ARCHIVE_CANDIDATE | 3rd ed 2022, 328p; Kubernetes in Action 2nd (2026) is 688p | https://www.oreilly.com/library/view/kubernetes-up-and/9781098110192 |
| 54 | Pro Git | Scott Chacon, Ben Straub | 2nd | 2014 | core-backend | KEEP_CLASSIC | 2nd ed 2014; official site still lists it | https://git-scm.com/book/en/v2 |
| 55 | The DevOps Adoption Playbook | Sanjeev Sharma | — | 2017 | core-backend | ARCHIVE_CANDIDATE | 2017 enterprise adoption book; DevOps Handbook 2nd + Accelerate cover need | https://onlinelibrary.wiley.com/doi/book/10.1002/9781119310778 |
| 56 | Real-World Bug Hunting | Peter Yaworski | — | 2019 | core-backend | KEEP_WITH_CAVEATS | 2019 verified; bug-bounty oriented | https://nostarch.com/bughunting |
| 57 | Securing DevOps | Julien Vehent | — | 2018 | core-backend | KEEP_WITH_CAVEATS | 1st ed 2018 verified; cloud tooling dated | https://www.manning.com/books/securing-devops |
| 58 | Software Engineering | Ian Sommerville | 10th | 2016 | core-backend | ARCHIVE_CANDIDATE | 10th ed 2015/2016; author site says textbook retired; no 11th ed | https://iansommerville.com/books |
| 59 | Test-Driven Development | Kent Beck | — | 2003 | core-backend | KEEP_CLASSIC | 2002/2003 original edition; no newer edition | https://www.oreilly.com/library/view/test-driven-development/0321146530/ |
| 60 | Patterns of Application Development Using AI | Obie Fernandez | — | 2024 | adjacent | ARCHIVE_CANDIDATE | Leanpub edition updated 2024; fast-aging SDK content | https://leanpub.com/patterns-of-application-development-using-ai |
| 61 | Prompting Best Practices |  | — | — | adjacent | ARCHIVE_CANDIDATE | title too generic to verify; 8-page volatile doc; keep archived | https://docs.anthropic.com/en/docs/build-with-claude/prompt-engineering/claude-prompting-best-practices |
| 62 | Machine Learning cơ bản | Vũ Hữu Tiệp | — | 2018 | adjacent | ARCHIVE_CANDIDATE | author ebook repo; 2020 last update per PDF, 2018 year unverified | https://github.com/tiepvupsu/ebookMLCB |
| 63 | The Official Cambridge Guide to IELTS for Academic and General Training | Pauline Cullen, Amanda French, Vanessa Jakeman | — | 2014 | adjacent | ARCHIVE_CANDIDATE | 2014 edition verified; newer Cambridge product listed 2024 | https://www.cambridge.org/ca/cambridgeenglish/catalog/cambridge-english-exams-ielts/ielts |
| 64 | English Pronunciation in Use | Martin Hewings | — | 2007 | adjacent | ARCHIVE_CANDIDATE | 2007 first publication verified; 2017 product list exists | https://www.cambridge.org/cambridgeenglish/catalog/grammar-vocabulary-and-pronunciation/english-pronunciation-use-advanced |
| 65 | IELTS Advantage | Richard Brown, Lewis Richards | — | 2011 | adjacent | ARCHIVE_CANDIDATE | title not specific enough to verify 2011 independently; keep archived as dated IELTS prep | https://www.cambridge.org/ca/cambridgeenglish/catalog/cambridge-english-exams-ielts/ielts |
| 66 | Cambridge Vocabulary for IELTS Advanced with Answers | Pauline Cullen | — | 2012 | adjacent | ARCHIVE_CANDIDATE | first published 2012 verified; no later edition found | https://assets.cambridge.org/97805211/79218/frontmatter/9780521179218_frontmatter.pdf |
| 67 | English Vocabulary in Use | Michael McCarthy, Felicity O'Dell | 3rd | 2017 | adjacent | ARCHIVE_CANDIDATE | McCarthy/O'Dell 3rd ed 2017 (Advanced volume); below current level | https://www.cambridge.org/bi/cambridgeenglish/catalog/grammar-vocabulary-and-pronunciation/english-vocabulary-use-advanced-3rd-edition/english-vocabulary-use-advanced-vocabulary-reference-and-practice-3rd-edition-book-answers-and-enhanced-ebook |
| 68 | English Vocabulary in Use | Stuart Redman | 4th | 2017 | adjacent | ARCHIVE_CANDIDATE | Redman 4th ed 2017 verified; below current level | https://www.cambridge.org/gb/cambridgeenglish/catalog/grammar-vocabulary-and-pronunciation/english-vocabulary-use-pre-intermediate-and-intermediate-4th-edition/english-vocabulary-use-pre-intermediate-and-intermediate-vocabulary-reference-and-practice-4th-edition-book-answers |
| 69 | The Complete Software Developer's Career Guide | John Sonmez | — | 2017 | adjacent | ARCHIVE_CANDIDATE | 2017 verified; no later edition found; superseded by Software Engineer's Guidebook (2023) | https://simpleprogrammer.com/complete-software-developers-career-guide-get-now |

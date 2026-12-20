---
title: YouTube Transcript Extraction
date: 2026-12-17
updated: 2026-12-19
---

# YouTube Bookmark Transcripts

Source: `sources/bookmarks/youtube-transcripts.jsonl` (local cache, gitignored because captions are copyrighted).

- YouTube bookmarks: **250**
- Single-video links with transcript fetched: **101** (18,304,431 characters)
- Single-video links with transcript errors: **98**
- Channel/playlist/browse links (not a single video): **51**

Error breakdown: IpBlocked: 93, TranscriptsDisabled: 4, VideoUnplayable: 1

Retry 2026-12-18 over IPv4: **+46 transcripts fetched** (55 → 101); 93 videos remain IP-rate-limited (HTTP 429). These are tier-3 sources; retry later or use a caption API.

Policy: captions stay local and are used only as tier-3 discovery notes; every technical claim in the Bible still cites official docs (tier 1) or books (tier 2).

## Transcripts fetched

| Title | Language | Chars | URL |
|---|---|---:|---|
| Gradle Tutorial - Crash Course | en | 21632 | https://www.youtube.com/watch?v=gKPMKRnnbXU |
| Working with Gradle in IntelliJ IDEA | en | 17988 | https://www.youtube.com/watch?v=6V6G3RyxEMk |
| Maven Tutorial - Crash Course | en | 24626 | https://www.youtube.com/watch?v=Xatr8AZLOsE |
| Multithreading for Beginners | en | 278561 | https://www.youtube.com/watch?v=gvQGKRlgop4&t=1546s |
| The Complete JAVA Ecosystem Explained in 18 Minutes | en | 18876 | https://www.youtube.com/watch?v=KBkHNI_nRLY |
| Build an Event Ticket Platform with Spring Boot | en | 439261 | https://www.youtube.com/watch?v=vK-KQZ8cpbU |
| Build Google Photos Clone with Spring Boot, React & ImageKit / Full Course | en | 205671 | https://www.youtube.com/watch?v=sP1km4m1CrY |
| How to Build Your First Spring Boot App (Theory Explained) | en | 153700 | https://www.youtube.com/watch?v=M2U4_t_PSRM |
| Java Full-Stack: Hotel Booking App With Spring Boot, Spring Security & React… | en | 439158 | https://www.youtube.com/watch?v=0XJu4Nnl0Kc |
| Learn Spring Boot in 8 Minutes (Beginner's Guide) | en | 7541 | https://www.youtube.com/watch?v=4jfFR-8QfL8 |
| Master Spring AI in One Video | en | 192065 | https://www.youtube.com/watch?v=SBJV_UyLqHA |
| Postgres + Spring-Boot Full-Stack Project | en | 216321 | https://www.youtube.com/watch?v=haHJLkILSts |
| Spring Boot 3 Microservices with Kubernetes and Angular Complete Course in 7… | en | 379940 | https://www.youtube.com/watch?v=yn_stY3HCr8 |
| Spring Security 7 Tutorial | en | 80492 | https://www.youtube.com/watch?v=IqW6NVxPaTc |
| LaTeX Course for Beginners | en | 1658725 | https://www.youtube.com/watch?v=4lKbesI5eLI |
| A Powerful Way To Make Editing Code In Neovim Even Better | en | 17777 | https://www.youtube.com/watch?v=CEMPq_r8UYQ |
| Effective Neovim setup for agentic coding towards 2027 | en | 6338 | https://www.youtube.com/watch?v=BhGWcQtq408 |
| I finally switched from VSCode To Neovim | en | 32077 | https://www.youtube.com/watch?v=VFaIq7PTIyU |
| I tried Neovim Distributions so you don't have to | en | 10112 | https://www.youtube.com/watch?v=bbHtl0Pxzj8&t=432s |
| LazyVim From Scratch To BEAST MODE | en | 19197 | https://www.youtube.com/watch?v=evCmP4hH7ZU |
| Neovim Config - Part 1 - Lazy Vim | en | 46195 | https://www.youtube.com/watch?v=ZWWxwwUsPNw |
| Neovim Config - Part 2 - Awesome Remaps and Restructuring Lazy Vim | en | 48350 | https://www.youtube.com/watch?v=c0Xmd4PGino |
| Neovim Config - Part 3 -- LSP | en | 56756 | https://www.youtube.com/watch?v=MuUrCcvE-Yw |
| Neovim in 100 Seconds | en | 2559 | https://www.youtube.com/watch?v=c4OyfL5o7DU |
| The Ultimate Neovim Setup Guide From Scratch | en | 119190 | https://www.youtube.com/watch?v=FGVY7gbaoQI |
| Vibe Coder Tries Neovim | en | 49244 | https://www.youtube.com/watch?v=CbQGeaa8XrQ |
| You Should Use A Neovim Distro If You Are New | en | 11445 | https://www.youtube.com/watch?v=6qSzFWRz6Ck |
| Zero to IDE with LazyVim | en | 15452 | https://www.youtube.com/watch?v=N93cTbtLCIM |
| 30 Vim commands you NEED TO KNOW (in just 10 minutes) | en | 11079 | https://www.youtube.com/watch?v=RSlrxE21l_k |
| Give Me 20 Minutes and I’ll Make You a Vim Motions Expert | en | 21908 | https://www.youtube.com/watch?v=z4eA2eC28qg |
| The 5 Stages of Vim | en | 8752 | https://www.youtube.com/watch?v=uYXlgZKdsFM |
| Vim As You Editor - Advanced Motions P1 | en | 10316 | https://www.youtube.com/watch?v=qZO9A5F6BZs |
| Vim as your editor - Advanced Motions P2 | en | 13992 | https://www.youtube.com/watch?v=uL9oOZStezw |
| Vim As Your Editor - Horizontal | en | 11457 | https://www.youtube.com/watch?v=5JGVtttuDQA |
| Vim As Your Editor - Introduction | en | 13771 | https://www.youtube.com/watch?v=X6AR2RMB5tE&list=PLm323Lc7iSW_wuxqmKx_xxNtJC_hJbQ7R |
| Vim As Your Editor - Introduction | en | 13771 | https://www.youtube.com/watch?v=X6AR2RMB5tE |
| Vim As Your Editor - Vertical Movements | en | 10882 | https://www.youtube.com/watch?v=KfENDDEpCsI |
| Vim in 100 Seconds | en | 11033 | https://www.youtube.com/watch?v=-txKSRn0qeA&t=36s |
| Vim Tutorial for Beginners | en | 73923 | https://www.youtube.com/watch?v=RZ4p-saaQkc&t=475s |
| An End-To-End Example With EventStoreDB | en | 39945 | https://www.youtube.com/watch?v=vIUw-jKpKfQ |
| Build a Full Stack Movie Streaming App – Go, React, MongoDB, OpenAI | en | 620404 | https://www.youtube.com/watch?v=jBf7of9JTV8 |
| Cache Systems Every Developer Should Know | en-US | 4863 | https://www.youtube.com/watch?v=dGAgxozNWFE |
| Build a FullStack Travel Planner App With NextJS, Google Maps, PostgreSQL | en | 193358 | https://www.youtube.com/watch?v=j7Qu65rUcsY |
| Faster SQL Queries in any JetBrains IDE | en | 2540 | https://www.youtube.com/watch?v=-MFoSwcPkb4&list=PLQ176FUIyIUaY35luxpLwwivq0Z4EPbqN&index=34 |
| SQL Full Course for Beginners (30 Hours) – From Zero to Hero | en | 1847696 | https://www.youtube.com/watch?v=SSKVgrwhzus |
| Relational Database Design – Full Course | en | 289271 | https://www.youtube.com/watch?v=26ls5lNiijk |
| Deploying Spring Boot Microservices to AWS / Docker + ECR + EC2 / Banking Sy… | en | 39944 | https://www.youtube.com/watch?v=bJSto5cvTaA |
| Full AWS DevOps Course for 2026 | en | 353216 | https://www.youtube.com/watch?v=UcxXSHDDUE8 |
| DevOps for Freshers / Bài 26: Triển khai Gitlab CI/CD dự án Docker / DevOps… | vi | 10945 | https://www.youtube.com/watch?v=LszmWAuIkMo&list=PLsvroIvFNP1KU8foUeCC-hbJbqnAggWL2&index=29 |
| #1 DOCKER LÀ GÌ - TẠI SAO CHÚNG TA LẠI CẦN DOCKER ? | vi | 12334 | https://www.youtube.com/watch?v=Y3zqsFpUzMk&list=PLncHg6Kn2JT4kLKJ_7uy0x4AdNrCHbe0n |
| 100+ Docker Concepts you Need to Know | en | 10241 | https://www.youtube.com/watch?v=rIrNIzy6U_g |
| Docker Containers and Kubernetes Fundamentals – Full Hands-On Course | en | 206023 | https://www.youtube.com/watch?v=kTp5xUtcalw |
| Docker Crash Course for Absolute Beginners [NEW] | en | 56671 | https://www.youtube.com/watch?v=pg19Z8LL06w |
| Docker Full Course 2026 | en | 379298 | https://www.youtube.com/watch?v=rjjES5IsPdg |
| Docker in 100 Seconds | en | 2453 | https://www.youtube.com/watch?v=Gjnup-PuquQ&pp=ygUGZG9ja2Vy |
| Docker the right way | en | 6042 | https://www.youtube.com/watch?v=betxwPpX8Bw |
| Complete Microservices with Go and Kubernetes | en | 169515 | https://www.youtube.com/watch?v=o8FZ_rN26oo |
| Docker vs. Kubernetes: The ONLY Video You Need to Finally Understand Contain… | en | 5675 | https://www.youtube.com/watch?v=oGPjzCBZGzg |
| Kubernetes Crash Course for Absolute Beginners [NEW] | en | 57069 | https://www.youtube.com/watch?v=s_o8dwzRlu4 |
| Kubernetes Explained in 100 Seconds | en | 2545 | https://www.youtube.com/watch?v=PziYflu8cB8 |
| Kubernetes Explained in 6 Minutes / k8s Architecture | en-US | 5730 | https://www.youtube.com/watch?v=TlHvYWVUZyc |
| Kubernetes Tutorial for Beginners [FULL COURSE in 4 Hours] | en | 174151 | https://www.youtube.com/watch?v=X48VuDVv0do |
| Learn Kubernetes in 6 Hours – Full Course with Real-World Project | en | 280530 | https://www.youtube.com/watch?v=_4uQI4ihGVU |
| The Complete Kubernetes Ecosystem Explained (How It Reshaped Modern IT) | en | 19208 | https://www.youtube.com/watch?v=YwLBEhAjWts |
| ✅ #1 / Giới Thiệu / Học Kubernetes (K8s) và Amazon EKS Tiếng Việt Full | vi | 5983 | https://www.youtube.com/watch?v=v5wZlQnHU3A&list=PL4NoNM0L1m73OHCWZ_7zgmLedi7zuqEbC |
| CNCF Kubernetes and Cloud Native Associate Certification Course (KCNA) | en | 757293 | https://www.youtube.com/watch?v=AplluksKvzI |
| DevOps In 5 Minutes / What Is DevOps?/ DevOps Explained / DevOps Tutorial Fo… | en | 4177 | https://www.youtube.com/watch?v=Xrgk023l4lI |
| What is DevOps? REALLY understand it / DevOps vs SRE | en | 29818 | https://www.youtube.com/watch?v=0yWAtQ6wYNM |
| A Complete Overview of DevOps | en | 14334 | https://www.youtube.com/watch?v=zG1cM9VSINg |
| AI Driven DevOps Project BootCamp | en | 16036 | https://www.youtube.com/watch?v=DSpfuizTuWQ |
| DevOps Full Course for Beginners 2025 | en | 286502 | https://www.youtube.com/watch?v=Tq0vZU7Hp_M |
| DevOps Full Course / Build and Deploy a Scalable Production Ready API | en | 259402 | https://www.youtube.com/watch?v=H5FAxTBuNM8 |
| The Absolute Beginner's Guide To Cloud Native | en | 23850 | https://www.youtube.com/watch?v=XNZvGHlpJ_4 |
| DevOps Jobs Are Disappearing - Here's Why You Should Celebrate | en | 5849 | https://www.youtube.com/watch?v=KW1X9xefE0Q |
| DON'T Become a DevOps Engineer - Do THIS Instead | en | 11368 | https://www.youtube.com/watch?v=395udE-nPAg |
| Should YOU Become A Devops Engineer | en | 5305 | https://www.youtube.com/watch?v=2D8VkHTbI8o |
| The DevOps Roadmap That Got Me Hired (No CS Degree, No Certs) | en | 57577 | https://www.youtube.com/watch?v=8s0DWeHuEaw |
| How to put an HTML website online (on the Internet) | en | 27346 | https://www.youtube.com/watch?v=p1QU3kLFPdg&list=PLEPye7A7EcQZrT3VSBb7jtxnxIfY3yyG6&index=3 |
| Computer Networking Course - Network Engineering [CompTIA Network+ Exam Prep] | en | 173702 | https://www.youtube.com/watch?v=qiQR5rTSshw |
| Computer Networking Fundamentals Course | en | 522366 | https://www.youtube.com/watch?v=fQbBPa0ADvs |
| Every Network Protocol Explained in 18 Minutes | en | 18481 | https://www.youtube.com/watch?v=4I2AZ1by_sY |
| YouTube – Computer Networking & DNS | en | 5387 | https://www.youtube.com/watch?v=TlDBIDlCQVM |
| 100+ Linux Things you Need to Know | en | 14152 | https://www.youtube.com/watch?v=LKCVKw9CzFo |
| AI Engineer Full Course in 3 Hours [FREE] | en | 157417 | https://www.youtube.com/watch?v=XFNggsFFZJw&t=253s |
| AI Engineering Full Course - Build and Deploy a Real AI App | en | 178416 | https://www.youtube.com/watch?v=XzjSx7u9mGw |
| Lauren Tan Reveals How to Build a 21+ Agent GrokBot Team | en | 52569 | https://www.youtube.com/watch?v=PcO998TSzIs |
| Overview of the new vibe coding experience in AI Studio | en | 5116 | https://www.youtube.com/watch?v=joa1N3HlDak |
| Assembly Language Programming with ARM – Full Tutorial for Beginners | en | 158154 | https://www.youtube.com/watch?v=gfmRrPjnEw4 |
| IT Fundamentals Course | en | 651107 | https://www.youtube.com/watch?v=4m9j6hlbf4g |
| 100+ Computer Science Concepts Explained | en | 15755 | https://www.youtube.com/watch?v=-uleG_Vecis |
| 70 Leetcode problems in 5+ hours (every data structure) (full tutorial) | en | 379019 | https://www.youtube.com/watch?v=lvO88XxNAzs |
| How to solve a Google coding interview question | en | 22160 | https://www.youtube.com/watch?v=Ti5vfu9arXQ |
| 1. Introduction to Algorithms | en | 9375 | https://www.youtube.com/watch?v=0IAPZzGSbME&list=PLDN4rrl48XKpZkf03iYFl-O29szjTrs_O |
| Data Structures - Full Course Using C and C++ | en | 507879 | https://www.youtube.com/watch?v=B31LgI4Y4DQ |
| Data Structures and Algorithms Mega Course | en | 2831616 | https://www.youtube.com/watch?v=xwI5OBEnsZU |
| Every Data Structure Simply Explained in 25 Minutes! | en | 27181 | https://www.youtube.com/watch?v=vVL6NFzr0Rg |
| Most Engineers Get Big O Wrong. Here's the Framework That Fixes It. | en | 22338 | https://www.youtube.com/watch?v=VtiZXaomOTg |
| Operating Systems Course for Beginners | en | 1262276 | https://www.youtube.com/watch?v=yK1uBHPdp30 |
| 4 Years of Computer Science Degree in 4 Hours - Full Course (FREE) | en | 186372 | https://www.youtube.com/watch?v=LJ_HY0AKZnM |
| Every Hacking Technique Explained in 18 Minutes | en | 20245 | https://www.youtube.com/watch?v=4Pa5vc0rdVc |
| 7 Authentication Concepts Every Developer Should Know | en | 18708 | https://www.youtube.com/watch?v=iX8g4LqF8p8 |

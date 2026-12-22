# Bookmark Link Issues — Detailed Diagnosis

Diagnosed: **129** links previously marked non-OK. Each URL was re-probed server-side with a browser User-Agent and redirects followed; DNS, TLS, response headers and body/title were inspected (Cloudflare DoH used to confirm public DNS).

**How to read:** `ok_on_recheck` and `local_dns_block` were checker/network false alarms;
`bot_challenge`, `waf_block` and most `rate_limited` links usually open in a normal browser;
`not_found_404`, `gone_410`, `removed_content`, `dns_not_found` are genuinely broken or
removed URLs; `timeout`, `tls_error`, `connection_error`, `server_error_5xx` need retry
or server-side fix.

## Summary by specific issue

| Category | Count | Meaning |
|---|---:|---|
| `local_dns_block` | 19 | Local DNS resolves to loopback (network/ISP block) — URL not broken |
| `tls_error` | 2 | TLS/certificate error (expired, self-signed, chain issue) |
| `connection_error` | 9 | Connection error (reset/refused/unreachable) |
| `bot_challenge` | 71 | Bot/JS challenge (Cloudflare/captcha/human check) — opens in a browser |
| `waf_block` | 23 | WAF/bot block (403/517 Access Denied) — browser may work |
| `auth_required` | 1 | HTTP 401 — login/authentication required |
| `rate_limited` | 1 | HTTP 429 — rate limited; retry later/browser |
| `bad_request_400` | 3 | HTTP 400 — server rejects this request |

## Local DNS resolves to loopback (network/ISP block) — URL not broken (`local_dns_block`) — 19

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| Cakhia TV - Xem Trực Tiếp Bóng Đá, Link Trực Tuyến hôm nay | https://cakhiavv.cc/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 172.67.133.27, 104.21.13.208. |
| Chợ Phim - Trăm phim một chợ | https://chophim.fit/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 15.197.162.184. |
| The Modern Java Developer Roadmap You Need in the AI Era | https://medium.com/@harrymarkjava/the-modern-java-developer-roadmap-you-need-in-the-ai-era-bac60aa24608 | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 162.159.153.4, 162.159.152.4. |
| Apache Hadoop vs Spark. “In a world drowning in data, how do… | https://medium.com/@heyamit10/apache-hadoop-vs-spark-f846060931c8 | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 162.159.153.4, 162.159.152.4. |
| The Dirty Secret Behind 1M RPS Spring Boot Systems (It’s Not the Code) | https://medium.com/@kotiavula6/the-dirty-secret-behind-1m-rps-spring-boot-systems-its-not-the-code-493ab4ad3af0?sk=d6748bdf9682c3602703872d34b50260 | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 162.159.152.4, 162.159.153.4. |
| Medium – Clean Architecture & SOLID | https://medium.com/@rudrakshnanavaty/clean-architecture-7c1b3b4cb181 | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 162.159.153.4, 162.159.152.4. |
| Rate limiting in Golang HTTP client / by Melchi Salins / MFloW / Medium | https://medium.com/mflow/rate-limiting-in-golang-http-client-a22fba15861a | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 162.159.153.4, 162.159.152.4. |
| RoPhim (Rổ Phim) - Trang xem phim mới, phim hay Vietsub chất lượng cao - RoPhim | https://rophimz.id/trang-chu | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 172.67.153.176, 104.21.32.186. |
| Tam Quốc TV - Xem trực tiếp bóng đá HD - Bình luận Tiếng Việt | https://sv2.tamquoc.live/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 172.67.179.243, 104.21.31.205. |
| BBC Home - Breaking News, World News, US News, Sports, Business, Innovation… | https://www.bbc.com/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.64.81, 151.101.128.81, 151.101.192.81, 151.101.0.81. |
| Java Programming | https://www.reddit.com/r/JavaProgramming/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.1.140, 151.101.65.140, 151.101.129.140, 151.101.193.140. |
| Piracy: ꜱᴀɪʟ ᴛʜᴇ ʜɪɢʜ ꜱᴇᴀꜱ | https://www.reddit.com/r/Piracy/wiki/megathread/games/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.129.140, 151.101.193.140, 151.101.1.140, 151.101.65.140. |
| SpringBoot | https://www.reddit.com/r/SpringBoot/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.193.140, 151.101.1.140, 151.101.65.140, 151.101.129.140. |
| Best resources to learn C++ : r/cpp_questions | https://www.reddit.com/r/cpp_questions/comments/rxx0z5/best_resources_to_learn_c/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.1.140, 151.101.65.140, 151.101.129.140, 151.101.193.140. |
| One Billion Row Challenge in Golang - From 95s to 1.96s : r/golang | https://www.reddit.com/r/golang/comments/1bhn2bd/one_billion_row_challenge_in_golang_from_95s_to/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.1.140, 151.101.65.140, 151.101.129.140, 151.101.193.140. |
| r/golang FAQ: Frequently Asked Questions | https://www.reddit.com/r/golang/wiki/r_golang_faqs/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.1.140, 151.101.65.140, 151.101.129.140, 151.101.193.140. |
| Java News/Tech/Discussion/etc. No programming help, no learning Java | https://www.reddit.com/r/java/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.129.140, 151.101.193.140, 151.101.1.140, 151.101.65.140. |
| Java help/tutorials/questions | https://www.reddit.com/r/javahelp/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.193.140, 151.101.1.140, 151.101.65.140, 151.101.129.140. |
| Learn Java | https://www.reddit.com/r/learnjava/ | error (None) | Local DNS resolves to loopback (127.0.0.1, ::1) in this environment; connection refused (curl exit 7). Local DNS/hosts/ISP block, not a broken URL. Public DNS (DoH): NOERROR -> 151.101.1.140, 151.101.65.140, 151.101.129.140, 151.101.193.140. |

## TLS/certificate error (expired, self-signed, chain issue) (`tls_error`) — 2

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| DB-Engines Ranking - popularity ranking of database management systems | https://db-engines.com/en/ranking | error (None) | TLS/certificate failure; curl exit 60: curl: (60) SSL certificate problem: unable to get local issuer certificate More details here: https://curl.se/docs/sslcerts.html  curl failed to verify the legitimacy of the server and therefore could not establish a secure connection to it Server answers HTTP 200 when TLS verific |
| Polymarket / The World's Largest Prediction Market™ | https://polymarket.com/ | error (None) | TLS/certificate failure; curl exit 60: curl: (60) SSL certificate problem: self-signed certificate More details here: https://curl.se/docs/sslcerts.html  curl failed to verify the legitimacy of the server and therefore could not establish a secure connection to it. To learn more Server answers HTTP 200 when TLS verific |

## Connection error (reset/refused/unreachable) (`connection_error`) — 9

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| Free resources / LearnEnglish | https://learnenglish.britishcouncil.org/free-resources | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| English grammar reference / LearnEnglish | https://learnenglish.britishcouncil.org/free-resources/grammar/english-grammar-reference | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| Practise English Writing Skills / LearnEnglish | https://learnenglish.britishcouncil.org/skills/writing | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| Free Online IELTS Practice & Sample Tests / Take IELTS | https://takeielts.britishcouncil.org/take-ielts/prepare/free-ielts-english-practice-tests | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| Free IELTS familiarisation test / Take IELTS | https://takeielts.britishcouncil.org/take-ielts/prepare/free-ielts-english-practice-tests/ielts-on-computer/familiarisation-test | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| Best Buy / Official Online Store / Shop Now & Save | https://www.bestbuy.com/ | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| IELTS Academic or IELTS General Training: transfer, cancellation and refund… | https://www.britishcouncil.vn/en/exam/ielts/cancellation-refund-policy | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| Cancellations or Deferments | https://www.britishcouncil.vn/sites/default/files/ielts_id_policy_-_vie_20241219.pdf | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |
| Kết quả IELTS – Thời gian và cách thức nhận bảng điểm IELTS / Hội đồng Anh | https://www.britishcouncil.vn/thi/ielts/ket-qua | error (None) | HTTP/2 stream reset by server (curl exit 92): curl: (92) HTTP/2 stream 1 reset by server (error 0x2 INTERNAL_ERROR) |

## Bot/JS challenge (Cloudflare/captcha/human check) — opens in a browser (`bot_challenge`) — 71

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| Home - Stack Overflow for Agents | https://agents.stackoverflow.com/all?sort=hot | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdced4d0308bc..., title='Just a moment...'); opens in a normal browser |
| APILayer: 40+ Production-Ready APIs, One Account, One Key | https://apilayer.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcf88b1fc370..., title='Just a moment...'); opens in a normal browser |
| Agent Arena Leaderboard: AI Agent Rankings & Benchmarks | https://arena.ai/leaderboard/agent | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdced3c99043b..., title='Just a moment...'); opens in a normal browser |
| Lounge<C++> / chat.stackoverflow.com | https://chat.stackoverflow.com/rooms/10/loungec | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcefbcf3c5f1..., title='Just a moment...'); opens in a normal browser |
| Cambridge Essential American English Dictionary | https://dictionary.cambridge.org/dictionary/essential-american-english/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcf3aad904ee..., title='Just a moment...'); opens in a normal browser |
| Cambridge Free English Dictionary and Thesaurus | https://dictionary.cambridge.org/us/dictionary/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcf468cd4ba3..., title='Just a moment...'); opens in a normal browser |
| English Grammar Today on Cambridge Dictionary | https://dictionary.cambridge.org/us/grammar/british-grammar/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcf53a547a6b..., title='Just a moment...'); opens in a normal browser |
| Hadoop và Apache Spark: Sức Mạnh Đằng Sau Dữ Liệu Lớn / Gamma | https://gamma.app/docs/Hadoop-va-Apache-Spark-Suc-Manh-ang-Sau-Du-Lieu-Lon-7plx5bekisgo7we?mode=doc | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcfa7b9f277e...); opens in a normal browser |
| FAQ · Wiki · CMake / Community · GitLab | https://gitlab.kitware.com/cmake/community/-/wikis/FAQ | blocked (403) | HTTP 403 bot verification page; title='Verifying connection...'; server=nginx; opens in a normal browser |
| Home · Wiki · CMake / Community · GitLab | https://gitlab.kitware.com/cmake/community/-/wikis/home | blocked (403) | HTTP 403 bot verification page; title='Verifying connection...'; server=nginx; opens in a normal browser |
| Grok – Conversational Assistants | https://grok.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcfee95e04ff..., title='Just a moment...'); opens in a normal browser |
| Grok – Code Generation & App Builders | https://grok.com/build | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdcffacdb9354..., title='Just a moment...'); opens in a normal browser |
| Free Brand Logos Logo Icon Pack - 90 Free Download Logos Logo Icons / IconScout | https://iconscout.com/free-icon-pack/brand-logos-1 | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd02480e0974..., title='Just a moment...'); opens in a normal browser |
| Job Search & Recruitment | https://jobs.vn.indeed.com/?from=gnav-jobsearch--indeedmobile&vjk=65fb070166f344ec | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd035a77f88a..., title='Security Check - Indeed.com'); opens in a normal browser |
| Important and Useful links from all over the LeetCode - Discuss - LeetCode | https://leetcode.com/discuss/post/665604/important-and-useful-links-from-all-over-ocy8/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd048fb9853f..., title='Just a moment...'); opens in a normal browser |
| The Pareto Problem Set - LeetCode | https://leetcode.com/problem-list/2yvx2ha6/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd048f84250b..., title='Just a moment...'); opens in a normal browser |
| LeetCode 75 - Study Plan - LeetCode | https://leetcode.com/studyplan/leetcode-75/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd048898bd68..., title='Just a moment...'); opens in a normal browser |
| Top 100 Liked - Study Plan - LeetCode | https://leetcode.com/studyplan/top-100-liked/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd059f42882e..., title='Just a moment...'); opens in a normal browser |
| Library Genesis | https://libgen.ac/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd328d99fd33..., title='Just a moment...'); opens in a normal browser |
| Gen.G Esports - Liquipedia League of Legends Wiki | https://liquipedia.net/leagueoflegends/Gen.G_Esports | blocked (403) | HTTP 403 bot verification page; title='Liquipedia'; server=nginx; opens in a normal browser |
| League of Legends Wiki / LOL / Liquipedia | https://liquipedia.net/leagueoflegends/Main_Page | blocked (403) | HTTP 403 bot verification page; title='Liquipedia'; server=nginx; opens in a normal browser |
| Gen.G - Leaguepedia / League of Legends Esports Wiki | https://lol.fandom.com/wiki/Gen.G | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd08cdb3a088..., title='Just a moment...'); opens in a normal browser |
| Leaguepedia / League of Legends Esports Wiki | https://lol.fandom.com/wiki/League_of_Legends_Esports_Wiki | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd097997c51a..., title='Just a moment...'); opens in a normal browser |
| Maven Repository: Search/Browse/Explore | https://mvnrepository.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd121a00bd75..., title='Just a moment...'); opens in a normal browser |
| Netflix TechBlog | https://netflixtechblog.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd0e28a8ff47..., title='Just a moment...'); opens in a normal browser |
| 5 million+ Stunning Free Images to Use Anywhere - Pixabay | https://pixabay.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd142e4f5783..., title='Just a moment...'); opens in a normal browser |
| Home / ACM Queue | https://queue.acm.org/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd1a39a66675..., title='ACM'); opens in a normal browser |
| Sci-Hub | https://sci-hub.ru/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (title='DDoS-Guard'); opens in a normal browser |
| Newest 'kubernetes' Questions - Server Fault | https://serverfault.com/questions/tagged/kubernetes | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd1f2b8e1c33..., title='Just a moment...'); opens in a normal browser |
| Newest 'kubernetes' Questions - Server Fault | https://serverfault.com/questions/tagged/kubernetes?newreg=b201bbf4cb9942d39ba7a4347edcbe38 | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd24df28008b..., title='Just a moment...'); opens in a normal browser |
| c++ faq - The Definitive C++ Book Guide and List - Stack Overflow | https://stackoverflow.com/questions/388242/the-definitive-c-book-guide-and-list | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd222ab2f930..., title='Just a moment...'); opens in a normal browser |
| generics - Difference between <? super T> and <? extends T> in Java - Stack… | https://stackoverflow.com/questions/4343202/difference-between-super-t-and-extends-t-in-java/33246935 | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd22f9566ae2..., title='Just a moment...'); opens in a normal browser |
| Newest 'go' Questions - Stack Overflow | https://stackoverflow.com/questions/tagged/go?tab=Newest | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd23de8a3f7a..., title='Just a moment...'); opens in a normal browser |
| 'c++' tag wiki - Stack Overflow | https://stackoverflow.com/tags/c%2B%2B/info | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd24a87248a2..., title='Just a moment...'); opens in a normal browser |
| 'go' tag wiki - Stack Overflow | https://stackoverflow.com/tags/go/info | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd25580e70ad..., title='Just a moment...'); opens in a normal browser |
| 'java' tag wiki - Stack Overflow | https://stackoverflow.com/tags/java/info | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd258a0e8325..., title='Just a moment...'); opens in a normal browser |
| How We Actually Pushed Spring Boot To 1M Requests/Second | https://the-java-architect.medium.com/how-we-actually-pushed-spring-boot-to-1m-requests-second-eb1e4b0228f4?sk=f0e71ee9a19e42484bdfd8e71e8a92d1 | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd2c880c1075..., title='Just a moment...'); opens in a normal browser |
| The New Stack / DevOps, Open Source, and Cloud Native News | https://thenewstack.io/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd27d977d837..., title='Just a moment...'); opens in a normal browser |
| Go Programming Language Overview and News - The New Stack | https://thenewstack.io/go/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd28dc63fdbe..., title='Just a moment...'); opens in a normal browser |
| Beautiful Free Images & Pictures / Unsplash | https://unsplash.com/ | blocked (401) | HTTP 401 browser/bot check; title='Checking your browser before accessing unsplash.com' |
| Everything you need to know about Design Systems | https://uxdesign.cc/everything-you-need-to-know-about-design-systems-54b109851969 | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd3c0fa64dce..., title='Just a moment...'); opens in a normal browser |
| The W3C Markup Validation Service | https://validator.w3.org/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd329eb4d509..., title='Just a moment...'); opens in a normal browser |
| Showing results for contents of text-input area - Nu Html Checker | https://validator.w3.org/nu/#textarea | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd33696303df..., title='Just a moment...'); opens in a normal browser |
| WeLib - 43 million books, 98 million papers. All free. All yours. | https://welib.st/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd38890bf936..., title='Just a moment...'); opens in a normal browser |
| Expanded Main Page - OSDev Wiki | https://wiki.osdev.org/Expanded_Main_Page | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd3b5ed30519..., title='Just a moment...'); opens in a normal browser |
| Event Sourcing - Presentation | https://www.canva.com/design/DAGs9pvsieU/Z7Nfz1u9JNqkziz9G2P9tA/edit | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd37d8c65fb0..., title='Canva'); opens in a normal browser |
| Event-Driven Architecture (EDA): Building Scalable and Resilient Systems | https://www.canva.com/design/DAGtrFzOw9g/YXGM3SeomHsqC2rCkXbnBA/edit | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd38990384e8..., title='Canva'); opens in a normal browser |
| CG-gamesPC.com / Download games free for PC | https://www.cg-gamespc.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd4e7cba9b8d..., title='Just a moment...'); opens in a normal browser |
| Class Central • Find the best courses, wherever they exist. | https://www.classcentral.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd395c054dd4..., title='Just a moment...'); opens in a normal browser |
| Learning Center / Cloudflare | https://www.cloudflare.com/learning/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd39886df8de..., title='Just a moment...'); opens in a normal browser |
| Dashboard / Docsity | https://www.docsity.com/en/dashboard/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd3acd8a08d1..., title='Just a moment...'); opens in a normal browser |
| Fiverr / Freelance services marketplace / Find top global talent | https://www.fiverr.com/ | blocked (403) | HTTP 403 bot verification page; title='It needs a human touch'; server=cloudflare; opens in a normal browser |
| Business Software and Services Reviews / G2 | https://www.g2.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-ray=a6dbdd3c4d4d5c0f..., title='g2.com'); opens in a normal browser |
| Recommended Jobs For You / Glassdoor Job Search | https://www.glassdoor.com/Job/index.htm | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd3ccf9bff8f..., title='Security / Glassdoor'); opens in a normal browser |
| InfoQ: Software Development News, Trends & Best Practices - InfoQ | https://www.infoq.com/ | blocked (405) | HTTP 405 + browser verification page; title='Human Verification'; server=awselb/2.0; script request blocked, browser works |
| Evolving Java news and case studies - InfoQ | https://www.infoq.com/java/ | blocked (405) | HTTP 405 + browser verification page; title='Human Verification'; server=awselb/2.0; script request blocked, browser works |
| Word Games & Quizzes / Merriam-Webster | https://www.merriam-webster.com/games | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd476c4004e0..., title='Just a moment...'); opens in a normal browser |
| Activity based Authorization Vs Role Based Authorization | https://www.oodlestechnologies.com/blogs/activity-based-authorization-vs-role-based-authorization/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd422ac4ffcc..., title='Just a moment...'); opens in a normal browser |
| Perplexity – Conversational Assistants | https://www.perplexity.ai/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd42edbcff8a..., title='Just a moment...'); opens in a normal browser |
| I want to learn Golang backend engineering for my first job as an intern or... | https://www.perplexity.ai/search/932e6dae-5b5f-470d-abb8-8e65071bea84 | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd438f590a14..., title='Just a moment...'); opens in a normal browser |
| I want to learn Java backend engineering for my first job as an intern or... | https://www.perplexity.ai/search/ff5f7e67-ba5e-492f-b21a-230a4be30853?login-source=requestAccessLoginGate&login-new=false | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd441f378746..., title='Just a moment...'); opens in a normal browser |
| Free Stock Photos, Royalty Free Stock Images & Copyright Free Pictures · Pexels | https://www.pexels.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd451ab3e694..., title='Just a moment...'); opens in a normal browser |
| Home of Project Management / Project Management Institute | https://www.pmi.org/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd4aacccf908..., title='Just a moment...'); opens in a normal browser |
| The Matrix Organization | https://www.pmi.org/learning/library/matrix-organization-structure-reason-evolution-1837 | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd4adf388065..., title='Just a moment...'); opens in a normal browser |
| Product Hunt – The best new products in tech. | https://www.producthunt.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd491bcacd2f..., title='Just a moment...'); opens in a normal browser |
| Remote Jobs / Work from Home jobs | https://www.remoterocketship.com/?page=1&sort=DateAdded | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd4cee4dff47..., title='Just a moment...'); opens in a normal browser |
| Sphere Online Judge (SPOJ) | https://www.spoj.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd57d8bff864..., title='Just a moment...'); opens in a normal browser |
| Trustpilot Reviews: Experience the power of customer reviews | https://www.trustpilot.com/ | blocked (403) | HTTP 403 bot verification page; title='Verifying Connection'; server=CloudFront; opens in a normal browser |
| Course: IELTS 7 Plus: Complete IELTS Preparation / Udemy | https://www.udemy.com/course/ielts-7-plus-ielts-preparation/learn/lecture/10300598#overview | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd50bf2f7373..., title='Just a moment...'); opens in a normal browser |
| Upwork / Hire Top Freelance Talent with Confidence | https://www.upwork.com/ | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd4fac3ea8f7..., title='Challenge - Upwork'); opens in a normal browser |
| Log In to Your Account / Upwork | https://www.upwork.com/ab/account-security/login?redir=%2Fab%2Fcreate-profile%2Fmin%2Fresume-import | blocked (403) | HTTP 403 Cloudflare JS/bot challenge (cf-mitigated=challenge, cf-ray=a6dbdd4fc8ad585b..., title='Challenge - Upwork'); opens in a normal browser |

## WAF/bot block (403/517 Access Denied) — browser may work (`waf_block`) — 23

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| Oracle Blogs | https://blogs.oracle.com/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='fw_error_www' |
| Oracle Blogs / Java | https://blogs.oracle.com/java/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='fw_error_www' |
| News / mysql | https://blogs.oracle.com/mysql/category/msq-announcements | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='fw_error_www' |
| Java Issue Tracker - Home - Java Issue Tracker | https://bugs.java/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Unexpected outage' |
| MySQL :: MySQL 26.10 Reference Manual | https://dev.mysql.com/doc/refman/26.10/en/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Technical Difficulties' |
| Java SE 21 Developer Professional / Oracle University | https://education.oracle.com/java-se-21-developer-professional/pexam_1Z0-830 | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiNetStorage; title='Oracle University' |
| MySQL :: MySQL Forums | https://forums.mysql.com/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Technical Difficulties' |
| Java Programming - Oracle Forums | https://forums.oracle.com/ords/apexds/domain/dev-community/category/java_programming | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='fw_error_www' |
| Harvard – CV Templates & ATS Guides | https://hwpi.harvard.edu/files/ocs/files/gsas-cvs-and-cover-letters.pdf | blocked (403) | HTTP 403 WAF/edge block; title='Access Denied' |
| IELTS Test Taker Portal | https://ieltsregistration.britishcouncil.org/ttp/ors/test-details/14766603/date-location | blocked (403) | HTTP 403 WAF/edge block; title='Access Denied' |
| What Is a Flowchart? / Lucidchart | https://lucid.co/diagram/flowchart/tutorial | blocked (403) | HTTP 403 WAF/edge block; title='Access Denied' |
| List Index - openjdk.org | https://mail.openjdk.org/mail/lists/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='OpenJDK Error' |
| Ops.java: The Destination for Java Administrators | https://ops.java/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Unexpected outage' |
| JDK Releases | https://ops.java/releases/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Unexpected outage' |
| Home - About - OpenJDK Wiki | https://wiki.openjdk.org/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='OpenJDK Error' |
| JavaFX Migration Guide - OpenJFX - OpenJDK Wiki | https://wiki.openjdk.org/spaces/OpenJFX/pages/162889752/JavaFX+Migration+Guide | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='OpenJDK Error' |
| Main - OpenJFX - OpenJDK Wiki | https://wiki.openjdk.org/spaces/OpenJFX/pages/8257538/Main | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='OpenJDK Error' |
| Main - Mission Control - OpenJDK Wiki | https://wiki.openjdk.org/spaces/jmc/overview | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='OpenJDK Error' |
| Lucidchart / Diagramming Powered By Intelligence | https://www.lucidchart.com/pages/landing?km_CPC_CampaignId=369684520&km_CPC_AdGroupID=1225955648609265&km_CPC_Keyword=lucidchart&km_CPC_MatchType=e&km_CPC_ExtensionID=%7Bextensionid%7D&km_CPC_Network=o&km_CPC_AdPosition=&km_CPC_Creative=&km_CPC_TargetID=kwd-76622376819042%3Aloc-166&km_CPC_Country=142897&km_CPC_Device=c&km_CPC_placement=&km_CPC_target=&mkt_query=lucidchart | blocked (403) | HTTP 403 WAF/edge block; title='Access Denied' |
| Mathworks – Machine Learning & Data Science | https://www.mathworks.com/products/matlab.html | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Access Denied' |
| NPR - Breaking News, Analysis, Music, Arts & Podcasts : NPR | https://www.npr.org/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Access Denied' |
| Business Intelligence and Analytics Software / Tableau | https://www.tableau.com/ | blocked (403) | HTTP 403 WAF/edge block; server=AkamaiGHost; title='Access Denied' |
| Z-library Project - eBook Library Z. Download free Books | https://z-library.sk/ | blocked (517) | HTTP 517 WAF/anti-bot block page; server=openresty; title='Access Denied / DiamWall' |

## HTTP 401 — login/authentication required (`auth_required`) — 1

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| Rust Language (@rust@social.rust-lang.org) - Rust Language Mastodon | https://social.rust-lang.org/@rust | blocked (403) | HTTP 403 login wall; title='Log in to continue'; server=nginx/1.31.10 |

## HTTP 429 — rate limited; retry later/browser (`rate_limited`) — 1

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| Expedia Travel: Vacation Homes, Hotels, Car Rentals, Flights & More | https://www.expedia.com/ | blocked (429) | HTTP 429 Too Many Requests |

## HTTP 400 — server rejects this request (`bad_request_400`) — 3

| Title | URL | Previous check | Specific issue |
|---|---|---|---|
| News for Developers / Facebook Developers | https://developers.facebook.com/blog/ | client_error (400) | HTTP 400 Bad Request; title='Error'. Facebook rejects automated requests; verify in a normal browser/logged-in session. |
| Scaling Memcache at Facebook - Meta Research | https://research.facebook.com/publications/scaling-memcache-at-facebook/ | client_error (400) | HTTP 400 Bad Request; title='Error'. Facebook rejects automated requests; verify in a normal browser/logged-in session. |
| Facebook – Diễn đàn & Mạng xã hội | https://www.facebook.com/ScholarshipforVietnameseStudents | client_error (400) | HTTP 400 Bad Request; title='Error'. Facebook rejects automated requests; verify in a normal browser/logged-in session. |

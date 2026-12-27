# Back-of-the-Envelope Estimation Cheat Sheet

Show assumptions, units, and the formula. Use round numbers in the interview and keep enough
precision to compare designs. Source anchors: AWS Well-Architected general design principles
(<https://docs.aws.amazon.com/wellarchitected/latest/framework/general-design-principles.html>)
and Google SRE service-level objectives
(<https://sre.google/sre-book/service-level-objectives/>).

## Constants

- Seconds per day: `86,400`
- Days per year: `365`
- Bytes: 1 KiB = 1,024 B; 1 MiB = 1,024 KiB; 1 GiB = 1,024 MiB; 1 TiB = 1,024 GiB
- Common latency budget examples: memory cache 1 ms; database indexed read 5-20 ms; cross-region
  call 50-150 ms. Measure your own system; these are planning prompts, not guarantees.

## Formulas

```text
requests_per_day = daily_active_users * requests_per_user_per_day
average_qps      = requests_per_day / 86,400
peak_qps         = average_qps * peak_factor
read_qps         = peak_qps * read_percent / 100
write_qps        = peak_qps * (100 - read_percent) / 100
storage_bytes    = requests_per_day * write_fraction * bytes_per_write
                   * 365 * retention_years * replication_factor
headroom_qps     = peak_qps * 2
```

The read/write split applies to peak QPS before the 2x headroom factor; headroom is additional
capacity above peak. The lab implementation is `CapacityEstimator.estimate(...)`.

## Worked example: URL shortener

Assumptions: 10 million daily active users, 2 requests per user per day, peak factor 3, 90% reads,
10% writes, 500 bytes per stored URL record, 5-year retention, replication factor 3.

```text
requests/day = 10,000,000 * 2 = 20,000,000
average QPS  = 20,000,000 / 86,400 = 231.5 QPS
peak QPS     = 231.5 * 3 = 694.4 QPS
headroom     = 694.4 * 2 = 1,388.9 QPS
read QPS     = 694.4 * 0.90 = 625.0 QPS
write QPS    = 694.4 * 0.10 = 69.4 QPS
daily writes = 20,000,000 * 0.10 = 2,000,000
storage      = 2,000,000 * 500 * 365 * 5 * 3 = 5.475e12 bytes
             = 5,099.0 GiB = 4.98 TiB
```

Design implication: reads dominate by 9:1, so cache the hot URL mappings and keep the redirect path
stateless. Writes are small enough for one primary plus replicas at this scale; plan sharding by
short code if write QPS grows 10x.

## Worked example: notification fan-out

Assumptions: 2 million daily active users, 5 events per user per day, peak factor 4, each event
creates 3 notifications of 300 bytes, 90-day retention, replication factor 2.

```text
requests/day = 2,000,000 * 5 = 10,000,000
average QPS  = 115.7 QPS
peak QPS     = 463.0 QPS
write QPS    = 463.0 QPS (fan-out creates notifications)
storage      = 10,000,000 * 3 * 300 * 90 * 2 = 1.62e12 bytes = 1,508.6 GiB
```

Design implication: write amplification comes from fan-out. Use a queue and workers, batch delivery
to the provider, and dead-letter failures. Ask whether the product needs 90 days of history.

## Sanity checks

- Is peak QPS at least the average? A peak factor below 1 is an input error.
- Does storage include replication and retention? A design without retention is unfinished.
- Are reads and writes split consistently with the product? A read-heavy social feed and a
  write-heavy audit log behave differently.
- Compare storage in GiB/TiB and call out whether the number is raw or replicated.
- State the headroom policy: 2x peak is a starting point, not a rule.

Related: [`CapacityEstimator.java`](../src/main/java/bible/career/interview/CapacityEstimator.java)

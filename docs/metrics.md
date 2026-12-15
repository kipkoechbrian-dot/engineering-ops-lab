# Metrics definitions

Input is UTF-8 CSV with the exact header `conclusion,duration_seconds`. Each nonblank row contains exactly one conclusion and a non-negative integer number of seconds, with no quoted fields or embedded commas. Malformed data fails fast.

- **Runs:** all valid input rows.
- **Success:** conclusion `success`.
- **Failed:** `failure`, `timed_out` and `startup_failure`.
- **Other:** all other nonempty conclusions, including `cancelled`, `skipped`, `neutral` and unfamiliar values.
- **Success rate:** successes divided by successes + failures; other conclusions are excluded. N/A when there are no successes or failures. This is not deployment success or change failure rate.
- **p50/p95:** nearest-rank percentiles of duration across all valid rows, including other outcomes. For a small sample p95 can be the slowest run. This p50 is the nearest-rank percentile, not an average of the two central values.

The optional exporter requests completed GitHub Actions workflow runs and estimates duration as `updated_at - run_started_at`. Timestamps, retries, missing runs and selection bias can distort results; it is not a billing or SLO metric. It skips runs with missing/invalid timestamps and exports up to the requested limit. Use consistent periods and workflow definitions for comparisons. Never claim an improvement from sample data.

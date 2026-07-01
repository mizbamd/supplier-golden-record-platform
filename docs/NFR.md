# Non-Functional Requirements (NFR): supplier-golden-record-platform

| Concern | Target |
|---|---|
| Golden record read latency (Cassandra) | p99 < 50 ms |
| CDC-to-golden materialization | p99 < 2 min end-to-end |
| Nightly batch reconciliation | Complete within 4 hours for 50K suppliers |
| Availability (serving API) | 99.9% |
| Data durability | Cassandra RF≥3 in production; Kafka retention ≥ 7 days |
| Auditability | 100% of golden scalars have `source_lineage` entry when populated |
| Security | Tax ID encrypted at rest; masked in logs and ELK (consumer responsibility) |
| Ordering | Per `legacy_supplier_id` ordering on golden-record topic |

## Capacity (tens of thousands of suppliers)
- ~50K golden suppliers × ~4 legacy grains avg ≈ 200K source rows.
- Golden record ~4–8 KB with JSON facets → ~400 MB serving data (fits single Cassandra DC).
- CDC peak: low thousands of changes/day; batch full reconcile off-peak.

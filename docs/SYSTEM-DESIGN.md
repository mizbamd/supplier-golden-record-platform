# System Design: supplier-golden-record-platform

## 1. Problem
Consolidate supplier master data from mainframe, SQL Server, and IBM DB2 into a golden record per
`LegacySupplierID`, preserving multi-country and multi-relationship-type facets, and distribute
changes reliably to hundreds of consumers.

## 2. Grains
| Grain | Key | Cardinality |
|---|---|---|
| Source row | `source_system + legacy_supplier_id + country + type_of_business` | Many per supplier |
| Golden | `golden_id` / `legacy_supplier_id` | One per supplier (v1 flat) |

## 3. Pipeline
```mermaid
flowchart TB
  sources[Legacy sources] --> land[Bronze landing]
  land --> cdc[Kafka CDC stream]
  land --> batch[Nightly batch]
  cdc --> match[Group by LegacySupplierID]
  batch --> match
  match --> survive[Survivorship engine]
  survive --> classify[Classification rules]
  classify --> mat[Materialize Cassandra]
  mat --> pub[Kafka golden-record.changed]
```

## 4. Cassandra tables
See [`schema.cql`](../src/main/resources/cassandra/schema.cql): `supplier_golden`,
`supplier_by_legacy_id`, `supplier_grain_xref`, `supplier_source_row`.

## 5. Survivorship
Documented in [SOP](SOP.md). Implementation: `SurvivorshipPolicy` + `SurvivorshipEngine`.

## 6. Failure modes
| Failure | Mitigation |
|---|---|
| Source CDC duplicate | Idempotent materialize via `survivorship_hash` |
| Conflicting legal names | Mainframe wins; lineage captures alternates |
| Kafka unavailable | Golden still served from Cassandra; publisher retries |
| Batch/stream disagree | Batch reconciliation wins; alert on hash change |

## 7. ADRs
- [0001-cassandra-as-serving-store.md](adr/0001-cassandra-as-serving-store.md)
- [0002-legacy-grain-vs-golden-grain.md](adr/0002-legacy-grain-vs-golden-grain.md)
- [0003-survivorship-source-priority.md](adr/0003-survivorship-source-priority.md)

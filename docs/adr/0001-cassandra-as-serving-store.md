# ADR 0001: Cassandra as the serving store (not the match engine)

## Status
Accepted

## Context
Supplier identity resolution requires grouping and field-level survivorship across heterogeneous
legacy rows. Cassandra excels at always-on, query-first reads at scale; it is a poor fit for ad-hoc
joins and fuzzy matching.

## Decision
Run match/survivorship/classification in the application pipeline; **materialize** golden records to
Cassandra for serving and xref lookups.

## Consequences
- Clear separation of compute vs serve.
- Cassandra schema optimized for `legacy_supplier_id` and grain xref queries.
- Match engine can evolve (rules, ML) without rewriting CQL.

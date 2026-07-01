# ADR 0003: Survivorship source priority

## Status
Accepted

## Context
The same supplier attribute (e.g. legal name vs payment terms) appears in multiple legacy systems
with different levels of trust.

## Decision
| Field group | Priority |
|---|---|
| Legal identity | Mainframe → DB2 → SQL |
| Operational | SQL → Mainframe → DB2 |
| International | DB2 → Mainframe → SQL |

Record the winning source in `source_lineage` for every populated scalar.

## Consequences
- Predictable, explainable golden records for auditors and stewards.
- SQL operational richness preserved without overwriting mainframe legal truth.

# Business Requirements Document (BRD): supplier-golden-record-platform

| Field | Value |
|---|---|
| Document | Business Requirements Document |
| Product | Supplier Golden Record (multi-source MDM) |
| Version | 1.0 |
| Status | Baselined |
| Owner | Enterprise Master Data / Supplier MDM |

## 1. Purpose
Define business requirements for building and governing a **Supplier Golden Record** from legacy
systems (mainframe, SQL Server, IBM DB2), classifying suppliers as **1P / DSV / 3P** across
countries, and distributing trusted supplier data to downstream retail systems.

## 2. Background
Supplier master data is fragmented across decades-old systems. Each system stores rows at the grain
`LegacySupplierID + CountryCode + TypeOfBusiness`. Procurement, finance, EDI, and analytics need a
single golden supplier per `LegacySupplierID` with lineage, survivorship, and timely change
notification.

## 3. Business objectives
| ID | Objective | Measure of success |
|---|---|---|
| OBJ-1 | One golden supplier per legacy ID | 100% of active legacy IDs resolve to a golden record |
| OBJ-2 | Correct classification | 1P/DSV/3P facets match steward-approved rules |
| OBJ-3 | Timely propagation | Downstream consumers receive changes within minutes (CDC) |
| OBJ-4 | Auditability | Every golden field traceable to a source system and row |
| OBJ-5 | Reconciliation | Nightly batch detects and corrects drift |

## 4. Scope
### In scope (v1)
- Ingest from mainframe, SQL Server, IBM DB2 (sample + CDC contract).
- Match/group by `LegacySupplierID`.
- Survivorship: mainframe legal, SQL operational, DB2 international.
- JSON facets for multi-type and multi-country presence.
- Cassandra serving layer and Kafka golden-record publication.
- Nightly batch reconciliation.

### Out of scope (v1)
- Parent/child supplier corporate hierarchy.
- Fuzzy matching / steward workbench for unmatched rows.
- SAP MDG product integration (pattern is portable).

## 5. Business requirements
| ID | Requirement | Priority |
|---|---|---|
| BR-1 | Land immutable source rows per system and legacy grain. | Must |
| BR-2 | Produce one golden record per `LegacySupplierID`. | Must |
| BR-3 | Apply survivorship rules with documented source priority. | Must |
| BR-4 | Classify 1P/DSV/3P with provenance in JSON facets. | Must |
| BR-5 | Publish `SupplierGoldenRecordChanged` on material change. | Must |
| BR-6 | Nightly reconciliation shall re-materialize all golden records. | Must |
| BR-7 | Support xref lookup by legacy grain composite key. | Should |

## 6. Assumptions
- `LegacySupplierID` is present on source rows (6-digit identifier).
- Tens of thousands of suppliers; hundreds of downstream consumers.
- Regulated retail environment requires tamper-evident lineage (v2: external audit sink).

# Standard Operating Procedure (SOP): supplier-golden-record-platform

## 1. Survivorship policy
| Field group | Winning source priority |
|---|---|
| Legal identity (name, tax ID, DUNS, GLN, entity type) | Mainframe → DB2 → SQL |
| Operational (payment terms, EDI, addresses, buyer) | SQL → Mainframe → DB2 |
| International/trade (incoterms, customs broker, import license) | DB2 → Mainframe → SQL |

On tie at same priority: latest `source_updated_at` wins. Record winner in `source_lineage`.

## 2. Classification rules
- Primary grain key includes `type_of_business` (1P, DSV, 3P).
- Supplemental inference from `vendor_class_cd`, `fulfillment_mode`.
- Merge into `relationship_types` JSON array — union distinct facets with provenance.
- Merge countries into `country_presence` JSON array with roles (`remit-to`, `ship-from`, `import`).

## 3. Steward override (v2)
Steward-approved values shall carry `confidence: steward` and override rule-based facets until
revoked. v1 demo uses rule-only classification.

## 4. Kafka topics
| Topic | Purpose | Key |
|---|---|---|
| `supplier.source.cdc` | Inbound legacy change events | `legacy_supplier_id` |
| `supplier.golden-record.changed` | Outbound golden materialization | `legacy_supplier_id` |

Partition by `legacy_supplier_id` hash for per-supplier ordering.

## 5. Nightly reconciliation
1. Reload full source snapshot (batch landing).
2. Re-run match → survivorship → classify → materialize.
3. Compare `survivorship_hash`; publish only on change.
4. Alert if golden count diverges from expected active legacy ID count.

## 6. On-call runbook
| Symptom | Action |
|---|---|
| Consumer lag on `supplier.golden-record.changed` | Scale consumer group; check poison messages / DLQ |
| Golden vs source mismatch | Run `POST /api/admin/reconcile`; inspect `source_lineage` |
| Missing supplier | Verify source row has `legacy_supplier_id`; check grain xref |

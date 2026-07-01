# Cost Savings Analysis: supplier-golden-record-platform

## 1. Problem cost (status quo)
| Cost driver | Estimate | Notes |
|---|---|---|
| Point-to-point supplier integrations | 40–80 interfaces | Each downstream team builds own extract from 3 legacy systems |
| Engineering maintenance | 2–4 FTE | Fragile file/API feeds, break on schema change |
| Data quality incidents | $500K–$2M/yr | Wrong remit-to, duplicate suppliers, misclassified 3P |
| Reconciliation labor | 0.5–1 FTE | Manual spreadsheet matching across systems |

## 2. Target state value
| Benefit | Mechanism |
|---|---|
| Retire N² integrations | One Kafka golden-record topic + xref API |
| Reduce duplicate supplier payments | Single golden legal entity + survivorship |
| Faster supplier onboarding | Operational attributes from SQL surfaced consistently |
| Audit-ready lineage | `source_lineage` + immutable source landing |

## 3. Illustrative annual savings (mid-size retail MDM program)
| Line item | Savings |
|---|---|
| Retire 30 point-to-point feeds @ $80K/yr each | $2.4M |
| Reduce AP mis-pay / duplicate vendor (conservative) | $400K |
| Reconciliation FTE reduction | $120K |
| **Total illustrative** | **~$2.9M/yr** |

Platform build: ~$800K–$1.2M one-time + $200K/yr operate → **payback < 12 months** at scale.

*Illustrative only — calibrate to your supplier count and integration inventory.*

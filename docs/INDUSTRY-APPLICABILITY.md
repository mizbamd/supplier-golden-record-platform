# Industry Applicability: supplier-golden-record-platform

| Industry | Supplier MDM use | Patterns demonstrated |
|---|---|---|
| Retail / grocery / club | Vendor master, remit-to, 1P/DSV/3P classification | Golden record, Kafka fan-out, Cassandra xref |
| Distribution / wholesale | Ship-from, payment terms, multi-DC | Survivorship, country facets |
| Healthcare supply chain | Supplier credentialing, sanction screen | Legal identity priority, lineage |
| Manufacturing | Multi-source vendor records | Legacy grain → golden consolidation |
| Financial services | Counterparty/vendor master | Audit lineage, immutable landing |

Domain origin: large-scale retail supplier master data. Implementation is domain-agnostic.

# ADR 0002: Legacy grain vs golden grain

## Status
Accepted

## Context
Legacy systems store one row per `LegacySupplierID + CountryCode + TypeOfBusiness`. Downstream
systems need one supplier entity with multi-country and multi-type facets.

## Decision
- **Source grain:** composite key including country and type.
- **Golden grain:** one record per `LegacySupplierID` (v1 — no parent hierarchy).
- Store multi-valued dimensions as JSON facets with provenance.

## Consequences
- Honest modeling of 1P+DSV+3P coexistence for the same supplier.
- Grain xref table enables stewards to trace any legacy row to its golden record.

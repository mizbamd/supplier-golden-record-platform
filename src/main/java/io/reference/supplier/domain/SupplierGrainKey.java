package io.reference.supplier.domain;

import java.util.Objects;

/** Legacy grain identity: LegacySupplierID + CountryCode + TypeOfBusiness. */
public record SupplierGrainKey(
        String legacySupplierId,
        String countryCode,
        RelationshipType typeOfBusiness) {

    public SupplierGrainKey {
        Objects.requireNonNull(legacySupplierId, "legacySupplierId");
        Objects.requireNonNull(countryCode, "countryCode");
        Objects.requireNonNull(typeOfBusiness, "typeOfBusiness");
    }

    public String compositeKey() {
        return legacySupplierId + "|" + countryCode + "|" + typeOfBusiness.code();
    }
}

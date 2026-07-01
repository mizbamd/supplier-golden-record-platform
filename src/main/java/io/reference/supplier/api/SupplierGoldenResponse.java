package io.reference.supplier.api;

import io.reference.supplier.domain.SupplierGoldenRecord;

public record SupplierGoldenResponse(
        String goldenId,
        String legacySupplierId,
        String legalName,
        String paymentTerms,
        String primaryCountry,
        String primaryRelationshipType,
        Object relationshipTypes,
        Object countryPresence,
        Object sourceLineage,
        long version,
        String survivorshipHash) {

    static SupplierGoldenResponse from(SupplierGoldenRecord golden) {
        return new SupplierGoldenResponse(
                golden.goldenId().toString(),
                golden.legacySupplierId(),
                golden.legalName(),
                golden.paymentTerms(),
                golden.primaryCountry(),
                golden.primaryRelationshipType(),
                golden.relationshipTypes(),
                golden.countryPresence(),
                golden.sourceLineage(),
                golden.version(),
                golden.survivorshipHash());
    }
}

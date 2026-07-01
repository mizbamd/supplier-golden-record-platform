package io.reference.supplier.kafka;

import io.reference.supplier.domain.SupplierGoldenRecord;

import java.time.Instant;
import java.util.UUID;

public record SupplierGoldenRecordChangedEvent(
        UUID eventId,
        UUID goldenId,
        String legacySupplierId,
        long version,
        String survivorshipHash,
        String primaryCountry,
        String primaryRelationshipType,
        Instant occurredAt) {

    public static SupplierGoldenRecordChangedEvent from(SupplierGoldenRecord golden) {
        return new SupplierGoldenRecordChangedEvent(
                UUID.randomUUID(),
                golden.goldenId(),
                golden.legacySupplierId(),
                golden.version(),
                golden.survivorshipHash(),
                golden.primaryCountry(),
                golden.primaryRelationshipType(),
                Instant.now());
    }
}

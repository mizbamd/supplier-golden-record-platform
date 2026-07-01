package io.reference.supplier.match;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Assigns a stable golden_id per LegacySupplierID (flat v1 — no parent hierarchy). */
@Component
public class GoldenIdAssigner {

    private final Map<String, UUID> legacyToGolden = new ConcurrentHashMap<>();

    public UUID assign(String legacySupplierId) {
        return legacyToGolden.computeIfAbsent(legacySupplierId, ignored -> UUID.randomUUID());
    }

    public UUID lookup(String legacySupplierId) {
        return legacyToGolden.get(legacySupplierId);
    }
}

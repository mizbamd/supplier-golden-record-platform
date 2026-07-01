package io.reference.supplier.survivorship;

import io.reference.supplier.classify.ClassificationRuleEngine;
import io.reference.supplier.domain.RelationshipType;
import io.reference.supplier.domain.SourceSupplierRecord;
import io.reference.supplier.domain.SourceSystem;
import io.reference.supplier.domain.SupplierGrainKey;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SurvivorshipEngineTest {

    private final SurvivorshipEngine engine = new SurvivorshipEngine(
            new ClassificationRuleEngine(),
            new com.fasterxml.jackson.databind.ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule()));

    @Test
    void mainframeWinsLegalSqlWinsOperationalAndFacetsMerge() {
        SourceSupplierRecord mainframe = row(SourceSystem.MAINFRAME, "MF-1", "004821", "US", RelationshipType.ONE_P,
                "Acme Foods International Inc", "NET30", null);
        SourceSupplierRecord sql = row(SourceSystem.SQL, "SQL-1", "004821", "US", RelationshipType.DSV,
                "Acme Foods Drop Ship Ops", "NET45", null);

        var golden = engine.buildGolden(UUID.randomUUID(), "004821", List.of(mainframe, sql), 1L);

        assertEquals("Acme Foods International Inc", golden.legalName());
        assertEquals("NET45", golden.paymentTerms());
        assertEquals(2, golden.relationshipTypes().size());
        assertTrue(golden.countryPresence().stream().anyMatch(facet -> facet.country().equals("US")));
    }

    private static SourceSupplierRecord row(
            SourceSystem system,
            String sourceKey,
            String legacyId,
            String country,
            RelationshipType type,
            String legalName,
            String paymentTerms,
            String incoterms) {
        return new SourceSupplierRecord(
                system,
                sourceKey,
                new SupplierGrainKey(legacyId, country, type),
                legalName,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                null,
                null,
                paymentTerms,
                "USD",
                null,
                null,
                10,
                1,
                true,
                null,
                null,
                "ACTIVE",
                "OWNED_INV",
                "OWNED",
                false,
                null,
                null,
                incoterms,
                Map.of(),
                Instant.parse("2026-01-01T00:00:00Z"),
                "TEST");
    }
}

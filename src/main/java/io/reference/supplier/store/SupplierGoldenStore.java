package io.reference.supplier.store;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.supplier.domain.CountryPresenceFacet;
import io.reference.supplier.domain.FieldLineage;
import io.reference.supplier.domain.RelationshipTypeFacet;
import io.reference.supplier.domain.SourceSupplierRecord;
import io.reference.supplier.domain.SupplierGoldenRecord;
import io.reference.supplier.domain.SupplierGrainKey;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-process golden-record store with Cassandra-shaped access patterns.
 * Production deployment maps the same contracts to Spring Data Cassandra tables
 * defined in resources/cassandra/schema.cql.
 */
@Repository
public class SupplierGoldenStore {

    private final ObjectMapper objectMapper;
    private final Map<UUID, SupplierGoldenRecord> goldenById = new ConcurrentHashMap<>();
    private final Map<String, UUID> goldenByLegacyId = new ConcurrentHashMap<>();
    private final Map<String, UUID> goldenByGrain = new ConcurrentHashMap<>();
    private final Map<String, List<SourceSupplierRecord>> sourceRowsByLegacy = new ConcurrentHashMap<>();

    public SupplierGoldenStore(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void saveSourceRow(SourceSupplierRecord row) {
        sourceRowsByLegacy
                .computeIfAbsent(row.legacySupplierId(), ignored -> new ArrayList<>())
                .removeIf(existing -> existing.sourceSystem() == row.sourceSystem()
                        && existing.sourceKey().equals(row.sourceKey()));
        sourceRowsByLegacy.get(row.legacySupplierId()).add(row);
    }

    public List<SourceSupplierRecord> findSourceRowsByLegacyId(String legacySupplierId) {
        return List.copyOf(sourceRowsByLegacy.getOrDefault(legacySupplierId, List.of()));
    }

    public void saveGolden(SupplierGoldenRecord golden, List<SourceSupplierRecord> sourceRows) {
        goldenById.put(golden.goldenId(), golden);
        goldenByLegacyId.put(golden.legacySupplierId(), golden.goldenId());
        for (SourceSupplierRecord row : sourceRows) {
            goldenByGrain.put(grainKey(row.grainKey()), golden.goldenId());
        }
    }

    public Optional<SupplierGoldenRecord> findGoldenById(UUID goldenId) {
        return Optional.ofNullable(goldenById.get(goldenId));
    }

    public Optional<SupplierGoldenRecord> findGoldenByLegacyId(String legacySupplierId) {
        UUID goldenId = goldenByLegacyId.get(legacySupplierId);
        return goldenId == null ? Optional.empty() : findGoldenById(goldenId);
    }

    public Optional<SupplierGoldenRecord> findGoldenByGrain(SupplierGrainKey grainKey) {
        UUID goldenId = goldenByGrain.get(grainKey(grainKey));
        return goldenId == null ? Optional.empty() : findGoldenById(goldenId);
    }

    public List<SupplierGoldenRecord> findAllGolden() {
        return List.copyOf(goldenById.values());
    }

    public SupplierGoldenEntity toEntity(SupplierGoldenRecord golden) {
        return new SupplierGoldenEntity(
                golden.goldenId(),
                golden.legacySupplierId(),
                golden.legalName(),
                golden.dbaName(),
                golden.taxId(),
                golden.dunsNumber(),
                golden.gln(),
                golden.legalEntityType(),
                golden.incorporationCountry(),
                golden.sanctionScreenStatus(),
                golden.w9OnFile(),
                golden.remitToAddressJson(),
                golden.shipFromAddressJson(),
                golden.paymentTerms(),
                golden.paymentCurrency(),
                golden.ediTradingPartnerId(),
                golden.apGlAccount(),
                golden.defaultLeadTimeDays(),
                golden.minimumOrderQty(),
                golden.activeFlag(),
                golden.buyerId(),
                golden.apContactEmail(),
                golden.operationalStatus(),
                golden.customsBrokerId(),
                golden.importLicenseRef(),
                golden.incoterms(),
                golden.primaryCountry(),
                golden.primaryRelationshipType(),
                writeJson(golden.relationshipTypes()),
                writeJson(golden.countryPresence()),
                writeJson(golden.sourceLineage()),
                golden.version(),
                golden.survivorshipHash(),
                golden.lastUpdated());
    }

    public SupplierGoldenRecord fromEntity(SupplierGoldenEntity entity) {
        return new SupplierGoldenRecord(
                entity.goldenId(),
                entity.legacySupplierId(),
                entity.legalName(),
                entity.dbaName(),
                entity.taxId(),
                entity.dunsNumber(),
                entity.gln(),
                entity.legalEntityType(),
                entity.incorporationCountry(),
                entity.sanctionScreenStatus(),
                entity.w9OnFile(),
                entity.remitToAddressJson(),
                entity.shipFromAddressJson(),
                entity.paymentTerms(),
                entity.paymentCurrency(),
                entity.ediTradingPartnerId(),
                entity.apGlAccount(),
                entity.defaultLeadTimeDays(),
                entity.minimumOrderQty(),
                entity.activeFlag(),
                entity.buyerId(),
                entity.apContactEmail(),
                entity.operationalStatus(),
                entity.customsBrokerId(),
                entity.importLicenseRef(),
                entity.incoterms(),
                entity.primaryCountry(),
                entity.primaryRelationshipType(),
                readJsonList(entity.relationshipTypesJson(), RelationshipTypeFacet.class),
                readJsonList(entity.countryPresenceJson(), CountryPresenceFacet.class),
                readJsonList(entity.sourceLineageJson(), FieldLineage.class),
                entity.version(),
                entity.survivorshipHash(),
                entity.lastUpdated());
    }

    private String grainKey(SupplierGrainKey grainKey) {
        return grainKey.compositeKey();
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private <T> List<T> readJsonList(String json, Class<T> type) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(
                    json,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, type));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }
}

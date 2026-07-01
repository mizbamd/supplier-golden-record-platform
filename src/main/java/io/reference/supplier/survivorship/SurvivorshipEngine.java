package io.reference.supplier.survivorship;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.supplier.classify.ClassificationRuleEngine;
import io.reference.supplier.domain.CountryPresenceFacet;
import io.reference.supplier.domain.FieldLineage;
import io.reference.supplier.domain.RelationshipTypeFacet;
import io.reference.supplier.domain.SourceSupplierRecord;
import io.reference.supplier.domain.SupplierGoldenRecord;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Component
public class SurvivorshipEngine {

    private final ClassificationRuleEngine classificationRuleEngine;
    private final ObjectMapper objectMapper;

    public SurvivorshipEngine(ClassificationRuleEngine classificationRuleEngine, ObjectMapper objectMapper) {
        this.classificationRuleEngine = classificationRuleEngine;
        this.objectMapper = objectMapper;
    }

    public SupplierGoldenRecord buildGolden(
            UUID goldenId,
            String legacySupplierId,
            List<SourceSupplierRecord> sourceRows,
            long version) {
        List<SourceSupplierRecord> rows = sourceRows.stream()
                .sorted(Comparator.comparing(SourceSupplierRecord::sourceUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        List<RelationshipTypeFacet> relationshipTypes = classificationRuleEngine.classifyRelationshipTypes(rows);
        List<CountryPresenceFacet> countryPresence = classificationRuleEngine.classifyCountryPresence(rows);

        List<FieldLineage> lineage = new ArrayList<>();
        lineage.add(SurvivorshipPolicy.lineage(rows, "legalName", SourceSupplierRecord::legalName, SurvivorshipPolicy.FieldGroup.LEGAL));
        lineage.add(SurvivorshipPolicy.lineage(rows, "paymentTerms", SourceSupplierRecord::paymentTerms, SurvivorshipPolicy.FieldGroup.OPERATIONAL));
        lineage.add(SurvivorshipPolicy.lineage(rows, "incoterms", SourceSupplierRecord::incoterms, SurvivorshipPolicy.FieldGroup.INTERNATIONAL));

        String primaryCountry = countryPresence.stream()
                .map(CountryPresenceFacet::country)
                .findFirst()
                .orElse(SurvivorshipPolicy.pick(rows, SourceSupplierRecord::countryCode, SurvivorshipPolicy.FieldGroup.LEGAL));

        String primaryRelationshipType = relationshipTypes.stream()
                .map(RelationshipTypeFacet::type)
                .findFirst()
                .orElse(rows.getFirst().typeOfBusiness().code());

        SupplierGoldenRecord record = new SupplierGoldenRecord(
                goldenId,
                legacySupplierId,
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::legalName, SurvivorshipPolicy.FieldGroup.LEGAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::dbaName, SurvivorshipPolicy.FieldGroup.LEGAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::taxId, SurvivorshipPolicy.FieldGroup.LEGAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::dunsNumber, SurvivorshipPolicy.FieldGroup.LEGAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::gln, SurvivorshipPolicy.FieldGroup.LEGAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::legalEntityType, SurvivorshipPolicy.FieldGroup.LEGAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::incorporationCountry, SurvivorshipPolicy.FieldGroup.LEGAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::sanctionScreenStatus, SurvivorshipPolicy.FieldGroup.LEGAL),
                rows.stream().anyMatch(SourceSupplierRecord::w9OnFile),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::remitToAddressJson, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::shipFromAddressJson, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::paymentTerms, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::paymentCurrency, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::ediTradingPartnerId, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::apGlAccount, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::defaultLeadTimeDays, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::minimumOrderQty, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                rows.stream().anyMatch(SourceSupplierRecord::activeFlag),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::buyerId, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::apContactEmail, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::operationalStatus, SurvivorshipPolicy.FieldGroup.OPERATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::customsBrokerId, SurvivorshipPolicy.FieldGroup.INTERNATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::importLicenseRef, SurvivorshipPolicy.FieldGroup.INTERNATIONAL),
                SurvivorshipPolicy.pick(rows, SourceSupplierRecord::incoterms, SurvivorshipPolicy.FieldGroup.INTERNATIONAL),
                primaryCountry,
                primaryRelationshipType,
                relationshipTypes,
                countryPresence,
                lineage,
                version,
                hash(recordPayload(rows, relationshipTypes, countryPresence)),
                Instant.now());

        return record;
    }

    private String recordPayload(
            List<SourceSupplierRecord> rows,
            List<RelationshipTypeFacet> relationshipTypes,
            List<CountryPresenceFacet> countryPresence) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("rows", rows.size());
            payload.put("relationshipTypes", relationshipTypes);
            payload.put("countryPresence", countryPresence);
            payload.put("legal", SurvivorshipPolicy.pick(rows, SourceSupplierRecord::legalName, SurvivorshipPolicy.FieldGroup.LEGAL));
            payload.put("paymentTerms", SurvivorshipPolicy.pick(rows, SourceSupplierRecord::paymentTerms, SurvivorshipPolicy.FieldGroup.OPERATIONAL));
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("failed to hash survivorship payload", exception);
        }
    }

    private static String hash(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}

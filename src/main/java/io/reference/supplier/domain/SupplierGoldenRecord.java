package io.reference.supplier.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RelationshipTypeFacet(
        String type,
        String sourceSystem,
        String inferredFrom,
        String sourceValue,
        String countryCode,
        String confidence) {}

public record CountryPresenceFacet(
        String country,
        List<String> roles,
        String sourceSystem,
        String sourceKey) {}

public record FieldLineage(
        String field,
        String value,
        String sourceSystem,
        String sourceKey) {}

public record SupplierGoldenRecord(
        UUID goldenId,
        String legacySupplierId,
        String legalName,
        String dbaName,
        String taxId,
        String dunsNumber,
        String gln,
        String legalEntityType,
        String incorporationCountry,
        String sanctionScreenStatus,
        boolean w9OnFile,
        String remitToAddressJson,
        String shipFromAddressJson,
        String paymentTerms,
        String paymentCurrency,
        String ediTradingPartnerId,
        String apGlAccount,
        Integer defaultLeadTimeDays,
        Integer minimumOrderQty,
        boolean activeFlag,
        String buyerId,
        String apContactEmail,
        String operationalStatus,
        String customsBrokerId,
        String importLicenseRef,
        String incoterms,
        String primaryCountry,
        String primaryRelationshipType,
        List<RelationshipTypeFacet> relationshipTypes,
        List<CountryPresenceFacet> countryPresence,
        List<FieldLineage> sourceLineage,
        long version,
        String survivorshipHash,
        Instant lastUpdated) {}

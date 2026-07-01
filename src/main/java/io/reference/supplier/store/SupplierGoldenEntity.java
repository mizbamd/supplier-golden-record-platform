package io.reference.supplier.store;

import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("supplier_golden")
public record SupplierGoldenEntity(
        @PrimaryKey UUID goldenId,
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
        String relationshipTypesJson,
        String countryPresenceJson,
        String sourceLineageJson,
        long version,
        String survivorshipHash,
        Instant lastUpdated) {}

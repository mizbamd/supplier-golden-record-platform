package io.reference.supplier.domain;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Immutable source-row snapshot as landed from mainframe, SQL Server, or DB2.
 * Grain uniqueness: legacySupplierId + countryCode + typeOfBusiness per source.
 */
public record SourceSupplierRecord(
        SourceSystem sourceSystem,
        String sourceKey,
        SupplierGrainKey grainKey,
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
        String vendorClassCd,
        String fulfillmentMode,
        boolean importFlag,
        String customsBrokerId,
        String importLicenseRef,
        String incoterms,
        Map<String, String> extendedAttributes,
        Instant sourceUpdatedAt,
        String batchId) {

    public String legacySupplierId() {
        return grainKey.legacySupplierId();
    }

    public String countryCode() {
        return grainKey.countryCode();
    }

    public RelationshipType typeOfBusiness() {
        return grainKey.typeOfBusiness();
    }
}

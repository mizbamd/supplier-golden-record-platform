package io.reference.supplier.classify;

import io.reference.supplier.domain.CountryPresenceFacet;
import io.reference.supplier.domain.RelationshipType;
import io.reference.supplier.domain.RelationshipTypeFacet;
import io.reference.supplier.domain.SourceSupplierRecord;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class ClassificationRuleEngine {

    public List<RelationshipTypeFacet> classifyRelationshipTypes(List<SourceSupplierRecord> rows) {
        Map<String, RelationshipTypeFacet> facets = new LinkedHashMap<>();
        for (SourceSupplierRecord row : rows) {
            String type = inferRelationshipType(row);
            String key = type + "|" + row.countryCode() + "|" + row.sourceSystem().code();
            facets.putIfAbsent(key, new RelationshipTypeFacet(
                    type,
                    row.sourceSystem().code(),
                    inferredFromColumn(row),
                    row.vendorClassCd() != null ? row.vendorClassCd() : row.fulfillmentMode(),
                    row.countryCode(),
                    "rule"));
        }
        return new ArrayList<>(facets.values());
    }

    public List<CountryPresenceFacet> classifyCountryPresence(List<SourceSupplierRecord> rows) {
        Map<String, CountryPresenceFacet> facets = new LinkedHashMap<>();
        for (SourceSupplierRecord row : rows) {
            String key = row.countryCode() + "|" + row.sourceSystem().code() + "|" + row.sourceKey();
            Set<String> roles = new LinkedHashSet<>();
            if (row.remitToAddressJson() != null && !row.remitToAddressJson().isBlank()) {
                roles.add("remit-to");
            }
            if (row.shipFromAddressJson() != null && !row.shipFromAddressJson().isBlank()) {
                roles.add("ship-from");
            }
            if (row.importFlag()) {
                roles.add("import");
            }
            if (roles.isEmpty()) {
                roles.add("registered");
            }
            facets.put(key, new CountryPresenceFacet(
                    row.countryCode(),
                    List.copyOf(roles),
                    row.sourceSystem().code(),
                    row.sourceKey()));
        }
        return new ArrayList<>(facets.values());
    }

    private String inferRelationshipType(SourceSupplierRecord row) {
        if (row.typeOfBusiness() != null) {
            return row.typeOfBusiness().code();
        }
        if (row.fulfillmentMode() != null && row.fulfillmentMode().equalsIgnoreCase("DROP_SHIP")) {
            return RelationshipType.DSV.code();
        }
        if (row.vendorClassCd() != null && row.vendorClassCd().equalsIgnoreCase("MARKETPLACE")) {
            return RelationshipType.THREE_P.code();
        }
        return RelationshipType.ONE_P.code();
    }

    private String inferredFromColumn(SourceSupplierRecord row) {
        if (row.fulfillmentMode() != null && !row.fulfillmentMode().isBlank()) {
            return "fulfillment_mode";
        }
        if (row.vendorClassCd() != null && !row.vendorClassCd().isBlank()) {
            return "vendor_class_cd";
        }
        return "type_of_business";
    }
}

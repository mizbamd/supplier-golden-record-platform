package io.reference.supplier.ingest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.supplier.domain.RelationshipType;
import io.reference.supplier.domain.SourceSupplierRecord;
import io.reference.supplier.domain.SourceSystem;
import io.reference.supplier.domain.SupplierGrainKey;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SourceRecordLoader {

    private final ObjectMapper objectMapper;

    public SourceRecordLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<SourceSupplierRecord> loadClasspathSamples() throws IOException {
        List<SourceSupplierRecord> records = new ArrayList<>();
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        for (Resource resource : resolver.getResources("classpath:data/samples/*.json")) {
            records.addAll(load(resource.getInputStream(), resource.getFilename()));
        }
        return records;
    }

    public List<SourceSupplierRecord> load(InputStream inputStream, String filename) throws IOException {
        List<Map<String, Object>> rows = objectMapper.readValue(inputStream, new TypeReference<>() {});
        List<SourceSupplierRecord> records = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            records.add(toRecord(row));
        }
        return records;
    }

    private SourceSupplierRecord toRecord(Map<String, Object> row) {
        SourceSystem sourceSystem = SourceSystem.fromCode(stringValue(row.get("source_system")));
        RelationshipType type = RelationshipType.fromCode(stringValue(row.get("type_of_business")));
        SupplierGrainKey grainKey = new SupplierGrainKey(
                stringValue(row.get("legacy_supplier_id")),
                stringValue(row.get("country_code")),
                type);

        @SuppressWarnings("unchecked")
        Map<String, String> extended = row.containsKey("extended_attributes")
                ? (Map<String, String>) row.get("extended_attributes")
                : Map.of();

        return new SourceSupplierRecord(
                sourceSystem,
                stringValue(row.get("source_key")),
                grainKey,
                stringValue(row.get("legal_name")),
                stringValue(row.get("dba_name")),
                stringValue(row.get("tax_id")),
                stringValue(row.get("duns_number")),
                stringValue(row.get("gln")),
                stringValue(row.get("legal_entity_type")),
                stringValue(row.get("incorporation_country")),
                stringValue(row.get("sanction_screen_status")),
                boolValue(row.get("w9_on_file")),
                jsonValue(row.get("remit_to_address")),
                jsonValue(row.get("ship_from_address")),
                stringValue(row.get("payment_terms")),
                stringValue(row.get("payment_currency")),
                stringValue(row.get("edi_trading_partner_id")),
                stringValue(row.get("ap_gl_account")),
                intValue(row.get("default_lead_time_days")),
                intValue(row.get("minimum_order_qty")),
                boolValue(row.get("active_flag")),
                stringValue(row.get("buyer_id")),
                stringValue(row.get("ap_contact_email")),
                stringValue(row.get("operational_status")),
                stringValue(row.get("vendor_class_cd")),
                stringValue(row.get("fulfillment_mode")),
                boolValue(row.get("import_flag")),
                stringValue(row.get("customs_broker_id")),
                stringValue(row.get("import_license_ref")),
                stringValue(row.get("incoterms")),
                extended,
                Instant.parse(stringValue(row.get("source_updated_at"))),
                stringValue(row.get("batch_id")));
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private boolean boolValue(Object value) {
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }
        return value != null && Boolean.parseBoolean(String.valueOf(value));
    }

    private Integer intValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private String jsonValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String string) {
            return string;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}

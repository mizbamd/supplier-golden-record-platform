package io.reference.supplier.kafka;

import io.reference.supplier.domain.SourceSupplierRecord;
import io.reference.supplier.ingest.SourceRecordLoader;
import io.reference.supplier.pipeline.SupplierGoldenRecordPipeline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Consumes CDC events from legacy source systems (mainframe, SQL, DB2) and
 * triggers incremental golden-record materialization.
 */
@Component
public class SourceRecordCdcConsumer {

    private static final Logger log = LoggerFactory.getLogger(SourceRecordCdcConsumer.class);

    private final SourceRecordLoader sourceRecordLoader;
    private final SupplierGoldenRecordPipeline pipeline;

    public SourceRecordCdcConsumer(SourceRecordLoader sourceRecordLoader, SupplierGoldenRecordPipeline pipeline) {
        this.sourceRecordLoader = sourceRecordLoader;
        this.pipeline = pipeline;
    }

    @KafkaListener(
            topics = "${supplier.kafka.source-cdc-topic:supplier.source.cdc}",
            groupId = "${supplier.kafka.consumer-group:supplier-mdm-materializer}")
    public void onSourceChange(Map<String, Object> payload) throws IOException {
        log.info("received CDC payload for legacy supplier {}", payload.get("legacy_supplier_id"));
        SourceSupplierRecord row = sourceRecordLoader.load(
                new java.io.ByteArrayInputStream(
                        new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsBytes(List.of(payload))),
                "cdc.json").getFirst();
        pipeline.processChange(row);
    }
}

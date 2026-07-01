package io.reference.supplier.pipeline;

import io.reference.supplier.domain.SourceSupplierRecord;
import io.reference.supplier.domain.SupplierGoldenRecord;
import io.reference.supplier.kafka.SupplierEventPublisher;
import io.reference.supplier.match.GoldenIdAssigner;
import io.reference.supplier.store.SupplierGoldenStore;
import io.reference.supplier.survivorship.SurvivorshipEngine;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SupplierGoldenRecordPipeline {

    private final GoldenIdAssigner goldenIdAssigner;
    private final SurvivorshipEngine survivorshipEngine;
    private final SupplierGoldenStore goldenStore;
    private final SupplierEventPublisher eventPublisher;

    public SupplierGoldenRecordPipeline(
            GoldenIdAssigner goldenIdAssigner,
            SurvivorshipEngine survivorshipEngine,
            SupplierGoldenStore goldenStore,
            SupplierEventPublisher eventPublisher) {
        this.goldenIdAssigner = goldenIdAssigner;
        this.survivorshipEngine = survivorshipEngine;
        this.goldenStore = goldenStore;
        this.eventPublisher = eventPublisher;
    }

    public List<SupplierGoldenRecord> processBatch(List<SourceSupplierRecord> sourceRows) {
        Map<String, List<SourceSupplierRecord>> grouped = new LinkedHashMap<>();
        for (SourceSupplierRecord row : sourceRows) {
            grouped.computeIfAbsent(row.legacySupplierId(), ignored -> new ArrayList<>()).add(row);
            goldenStore.saveSourceRow(row);
        }

        List<SupplierGoldenRecord> results = new ArrayList<>();
        for (Map.Entry<String, List<SourceSupplierRecord>> entry : grouped.entrySet()) {
            results.add(materialize(entry.getKey(), entry.getValue()));
        }
        return results;
    }

    public SupplierGoldenRecord processChange(SourceSupplierRecord row) {
        goldenStore.saveSourceRow(row);
        List<SourceSupplierRecord> allRows = goldenStore.findSourceRowsByLegacyId(row.legacySupplierId());
        return materialize(row.legacySupplierId(), allRows);
    }

    private SupplierGoldenRecord materialize(String legacySupplierId, List<SourceSupplierRecord> rows) {
        UUID goldenId = goldenIdAssigner.assign(legacySupplierId);
        long nextVersion = goldenStore.findGoldenByLegacyId(legacySupplierId)
                .map(existing -> existing.version() + 1)
                .orElse(1L);

        SupplierGoldenRecord golden = survivorshipEngine.buildGolden(goldenId, legacySupplierId, rows, nextVersion);
        SupplierGoldenRecord previous = goldenStore.findGoldenByLegacyId(legacySupplierId).orElse(null);
        if (previous != null && previous.survivorshipHash().equals(golden.survivorshipHash())) {
            return previous;
        }

        goldenStore.saveGolden(golden, rows);
        eventPublisher.publishChanged(golden);
        return golden;
    }
}

package io.reference.supplier.api;

import io.reference.supplier.batch.NightlyReconciliationJob;
import io.reference.supplier.domain.RelationshipType;
import io.reference.supplier.domain.SupplierGoldenRecord;
import io.reference.supplier.domain.SupplierGrainKey;
import io.reference.supplier.ingest.SourceRecordLoader;
import io.reference.supplier.pipeline.SupplierGoldenRecordPipeline;
import io.reference.supplier.store.SupplierGoldenStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierGoldenStore goldenStore;

    public SupplierController(SupplierGoldenStore goldenStore) {
        this.goldenStore = goldenStore;
    }

    @GetMapping("/legacy/{legacySupplierId}")
    public ResponseEntity<SupplierGoldenResponse> byLegacy(@PathVariable String legacySupplierId) {
        return goldenStore.findGoldenByLegacyId(legacySupplierId)
                .map(SupplierGoldenResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/golden/{goldenId}")
    public ResponseEntity<SupplierGoldenResponse> byGolden(@PathVariable UUID goldenId) {
        return goldenStore.findGoldenById(goldenId)
                .map(SupplierGoldenResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/grain/{legacySupplierId}/{countryCode}/{typeOfBusiness}")
    public ResponseEntity<SupplierGoldenResponse> byGrain(
            @PathVariable String legacySupplierId,
            @PathVariable String countryCode,
            @PathVariable String typeOfBusiness) {
        SupplierGrainKey grainKey = new SupplierGrainKey(
                legacySupplierId,
                countryCode,
                RelationshipType.fromCode(typeOfBusiness));
        return goldenStore.findGoldenByGrain(grainKey)
                .map(SupplierGoldenResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<SupplierGoldenResponse> listAll() {
        return goldenStore.findAllGolden().stream().map(SupplierGoldenResponse::from).toList();
    }
}

@RestController
@RequestMapping("/api/admin")
class AdminController {

    private final SourceRecordLoader sourceRecordLoader;
    private final SupplierGoldenRecordPipeline pipeline;
    private final NightlyReconciliationJob reconciliationJob;

    AdminController(
            SourceRecordLoader sourceRecordLoader,
            SupplierGoldenRecordPipeline pipeline,
            NightlyReconciliationJob reconciliationJob) {
        this.sourceRecordLoader = sourceRecordLoader;
        this.pipeline = pipeline;
        this.reconciliationJob = reconciliationJob;
    }

    @PostMapping("/ingest/samples")
    public List<SupplierGoldenResponse> ingestSamples() throws IOException {
        return pipeline.processBatch(sourceRecordLoader.loadClasspathSamples()).stream()
                .map(SupplierGoldenResponse::from)
                .toList();
    }

    @PostMapping("/reconcile")
    public ResponseEntity<String> reconcileNow() throws IOException {
        reconciliationJob.reconcile();
        return ResponseEntity.accepted().body("reconciliation started");
    }
}

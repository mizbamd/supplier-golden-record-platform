package io.reference.supplier.batch;

import io.reference.supplier.ingest.SourceRecordLoader;
import io.reference.supplier.pipeline.SupplierGoldenRecordPipeline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Nightly reconciliation: full sample reload + survivorship re-materialization. */
@Component
public class NightlyReconciliationJob {

    private static final Logger log = LoggerFactory.getLogger(NightlyReconciliationJob.class);

    private final SourceRecordLoader sourceRecordLoader;
    private final SupplierGoldenRecordPipeline pipeline;

    public NightlyReconciliationJob(SourceRecordLoader sourceRecordLoader, SupplierGoldenRecordPipeline pipeline) {
        this.sourceRecordLoader = sourceRecordLoader;
        this.pipeline = pipeline;
    }

    @Scheduled(cron = "${supplier.batch.reconcile-cron:0 0 2 * * *}")
    public void reconcile() throws IOException {
        log.info("starting nightly supplier golden-record reconciliation");
        pipeline.processBatch(sourceRecordLoader.loadClasspathSamples());
        log.info("nightly reconciliation complete");
    }
}

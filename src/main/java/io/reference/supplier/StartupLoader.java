package io.reference.supplier;

import io.reference.supplier.ingest.SourceRecordLoader;
import io.reference.supplier.pipeline.SupplierGoldenRecordPipeline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StartupLoader {

    private static final Logger log = LoggerFactory.getLogger(StartupLoader.class);

    @Bean
    CommandLineRunner loadSampleSuppliers(
            SourceRecordLoader loader,
            SupplierGoldenRecordPipeline pipeline) {
        return args -> {
            var records = loader.loadClasspathSamples();
            var golden = pipeline.processBatch(records);
            log.info("loaded {} source rows into {} golden supplier records", records.size(), golden.size());
        };
    }
}

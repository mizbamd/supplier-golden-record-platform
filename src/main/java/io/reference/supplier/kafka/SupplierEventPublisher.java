package io.reference.supplier.kafka;

import io.reference.supplier.domain.SupplierGoldenRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class SupplierEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(SupplierEventPublisher.class);

    private final KafkaTemplate<String, SupplierGoldenRecordChangedEvent> kafkaTemplate;
    private final String topic;
    private final boolean enabled;

    public SupplierEventPublisher(
            KafkaTemplate<String, SupplierGoldenRecordChangedEvent> kafkaTemplate,
            @Value("${supplier.kafka.golden-record-topic:supplier.golden-record.changed}") String topic,
            @Value("${supplier.kafka.enabled:true}") boolean enabled) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.enabled = enabled;
    }

    public void publishChanged(SupplierGoldenRecord golden) {
        SupplierGoldenRecordChangedEvent event = SupplierGoldenRecordChangedEvent.from(golden);
        if (!enabled) {
            log.info("kafka disabled; would publish {} for legacy {}", event.eventId(), golden.legacySupplierId());
            return;
        }
        kafkaTemplate.send(topic, golden.legacySupplierId(), event);
        log.info("published SupplierGoldenRecordChanged legacy={} version={}", golden.legacySupplierId(), golden.version());
    }
}

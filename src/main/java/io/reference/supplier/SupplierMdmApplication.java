package io.reference.supplier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.cassandra.CassandraAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = CassandraAutoConfiguration.class)
@EnableScheduling
public class SupplierMdmApplication {

    public static void main(String[] args) {
        SpringApplication.run(SupplierMdmApplication.class, args);
    }
}

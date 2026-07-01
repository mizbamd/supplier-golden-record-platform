package io.reference.supplier.survivorship;

import io.reference.supplier.domain.FieldLineage;
import io.reference.supplier.domain.SourceSupplierRecord;
import io.reference.supplier.domain.SourceSystem;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/** Field-group survivorship: mainframe legal, SQL operational, DB2 international. */
public final class SurvivorshipPolicy {

    private SurvivorshipPolicy() {}

    public static <T> T pick(
            List<SourceSupplierRecord> records,
            Function<SourceSupplierRecord, T> extractor,
            FieldGroup group) {
        return records.stream()
                .map(record -> new Ranked<>(record, extractor.apply(record)))
                .filter(ranked -> ranked.value() != null && !isBlank(ranked.value()))
                .sorted(Comparator
                        .comparingInt((Ranked<T> ranked) -> priority(group, ranked.record().sourceSystem()))
                        .thenComparing(ranked -> ranked.record().sourceUpdatedAt(), Comparator.nullsLast(Comparator.reverseOrder())))
                .map(Ranked::value)
                .findFirst()
                .orElse(null);
    }

    public static FieldLineage lineage(
            List<SourceSupplierRecord> records,
            String fieldName,
            Function<SourceSupplierRecord, String> extractor,
            FieldGroup group) {
        return records.stream()
                .map(record -> new Ranked<>(record, extractor.apply(record)))
                .filter(ranked -> ranked.value() != null && !isBlank(ranked.value()))
                .sorted(Comparator
                        .comparingInt((Ranked<String> ranked) -> priority(group, ranked.record().sourceSystem()))
                        .thenComparing(ranked -> ranked.record().sourceUpdatedAt(), Comparator.nullsLast(Comparator.reverseOrder())))
                .findFirst()
                .map(ranked -> new FieldLineage(
                        fieldName,
                        ranked.value(),
                        ranked.record().sourceSystem().code(),
                        ranked.record().sourceKey()))
                .orElse(new FieldLineage(fieldName, null, null, null));
    }

    private static int priority(FieldGroup group, SourceSystem system) {
        return switch (group) {
            case LEGAL -> switch (system) {
                case MAINFRAME -> 1;
                case DB2 -> 2;
                case SQL -> 3;
            };
            case OPERATIONAL -> switch (system) {
                case SQL -> 1;
                case MAINFRAME -> 2;
                case DB2 -> 3;
            };
            case INTERNATIONAL -> switch (system) {
                case DB2 -> 1;
                case MAINFRAME -> 2;
                case SQL -> 3;
            };
        };
    }

    private static boolean isBlank(Object value) {
        if (value instanceof String string) {
            return string.isBlank();
        }
        return false;
    }

    public enum FieldGroup {
        LEGAL, OPERATIONAL, INTERNATIONAL
    }

    private record Ranked<T>(SourceSupplierRecord record, T value) {
        Ranked {
            Objects.requireNonNull(record);
        }
    }
}

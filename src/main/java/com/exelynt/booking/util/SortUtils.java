package com.exelynt.booking.util;

import org.springframework.data.domain.Sort;

import java.util.Locale;
import java.util.Set;

/**
 * Validates client-supplied sort parameters against a fixed whitelist of
 * entity fields before they are ever handed to Spring Data / Hibernate.
 * <p>
 * Without this, passing an arbitrary/unknown field straight into
 * {@code Sort.by(...)} lets Hibernate attempt to resolve it as a property
 * path and throw an unchecked {@code InvalidDataAccessApiUsageException} at
 * query-execution time (a 500, with no clean validation message). Here we
 * fail fast with a controlled {@link IllegalArgumentException} that the
 * {@code GlobalExceptionHandler} turns into a 400 Bad Request instead.
 */
public final class SortUtils {

    private SortUtils() {
    }

    /**
     * @param sortParam     raw value, e.g. "price,desc" or just "price" (defaults to asc).
     *                      May be null/blank, in which case {@code defaultSort} is used.
     * @param allowedFields whitelist of field names that are safe to sort by.
     * @param defaultSort   fallback sort to use when sortParam is not supplied.
     */
    public static Sort buildSort(String sortParam, Set<String> allowedFields, Sort defaultSort) {
        if (sortParam == null || sortParam.isBlank()) {
            return defaultSort;
        }

        String[] parts = sortParam.split(",");
        String field = parts[0].trim();
        String directionRaw = parts.length > 1 ? parts[1].trim() : "asc";

        if (!allowedFields.contains(field)) {
            throw new IllegalArgumentException(
                    "Invalid sort field '" + field + "'. Allowed values: " + allowedFields);
        }

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(directionRaw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid sort direction '" + directionRaw + "'. Use 'asc' or 'desc'.");
        }

        return Sort.by(direction, field);
    }
}

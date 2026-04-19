package org.excelflow.exceptions.core;

import org.excelflow.exceptions.ExcelException;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Thrown when one or more fields fail to convert during POJO mapping.
 *
 * <p>This exception aggregates all {@link FieldConversionException} instances
 * collected during a single row mapping operation, allowing the user to
 * identify <em>all</em> problematic fields in one attempt instead of
 * fixing them one at a time.
 *
 * <p>The message is a consolidated summary of all field errors.
 *
 * @see FieldConversionException
 * @see org.excelflow.core.mapper.DefaultRowMapper
 * @author Hansee Jimenez Perez
 */
public class RowMappingException extends ExcelException {

    private final List<FieldConversionException> fieldErrors;

    /**
     * Creates an exception aggregating all field conversion errors.
     *
     * @param fieldErrors the list of individual field conversion failures (must not be empty)
     */
    public RowMappingException(List<FieldConversionException> fieldErrors) {
        super("error.conversion.row", buildFieldSummary(fieldErrors));
        this.fieldErrors = Collections.unmodifiableList(fieldErrors);
    }

    /**
     * Returns the unmodifiable list of individual field conversion errors.
     *
     * @return the list of {@link FieldConversionException} instances
     */
    public List<FieldConversionException> getFieldErrors() {
        return fieldErrors;
    }

    private static String buildFieldSummary(List<FieldConversionException> errors) {
        return errors.stream()
                .map(e -> String.format("[%s]: %s", e.getFieldName(), e.getCause().getMessage()))
                .collect(Collectors.joining("; "));
    }
}


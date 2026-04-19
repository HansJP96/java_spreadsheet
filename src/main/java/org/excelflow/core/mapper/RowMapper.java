package org.excelflow.core.mapper;

import java.util.Map;

/**
 * Strategy interface for bidirectional conversion between POJOs and
 * header-value maps.
 *
 * <p>Implementations define <em>how</em> the mapping happens (e.g.,
 * reflection-based, manual, code-generated). The framework injects a
 * concrete {@code RowMapper} into processors at construction time via
 * {@link org.excelflow.core.ExcelProcessorFactory}.
 *
 * <p>This interface is intentionally decoupled from Apache POI types
 * so that it can be reused with any tabular data source (Excel, CSV, etc.).
 *
 * @see DefaultRowMapper
 * @see org.excelflow.core.ExcelProcessor
 * @author Hansee Jimenez Perez
 */
public interface RowMapper {

    /**
     * Maps a header-value row to a new instance of the given model class.
     *
     * <p>Only fields recognized by the implementation (e.g., annotated with
     * {@link org.excelflow.annotations.ExcelMapper}) are populated.
     *
     * @param modelClass the target class (must have a public no-arg constructor)
     * @param rowData    an ordered map of header names to cell values
     * @param <T>        the model type
     * @return a new instance with recognized fields populated
     */
    <T> T toInstance(Class<T> modelClass, Map<String, String> rowData);

    /**
     * Extracts field values from a model instance into a header-value map.
     *
     * <p>This is the inverse of {@link #toInstance}: it reads recognized fields
     * and produces a map suitable for writing to a tabular data target.
     *
     * @param instance the model instance to read from
     * @param <T>      the model type
     * @return a map of header names to field values
     */
    <T> Map<String, String> toRowMap(T instance);
}


package org.excelflow.core;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.excelflow.core.mapper.DefaultRowMapper;
import org.excelflow.core.mapper.RowMapper;
import org.excelflow.core.mapper.TypeConverterRegistry;
import org.excelflow.core.mapper.converter.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Factory for creating {@link ExcelReader} and {@link ExcelWriter} instances.
 *
 * <p>This is the primary entry point for the ExcelFlow framework.
 * Use the static factory methods to obtain configured reader or writer instances.
 * All instances are wired with a {@link DefaultRowMapper} backed by the
 * built-in {@link TypeConverterRegistry} by default; overloads accepting a
 * custom {@link RowMapper} or {@link TypeConverterRegistry} allow advanced customization.
 *
 * <p>Example:
 * <pre>{@code
 * // Reading by sheet name
 * ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", "Sheet1");
 *
 * // Reading by sheet index
 * ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", 0);
 *
 * // Writing (creates a copy of source, saves to destination)
 * ExcelWriter writer = ExcelProcessorFactory.createWriter("source.xlsx", 0, "output.xlsx");
 *
 * // With a custom RowMapper
 * ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", 0, customMapper);
 *
 * // With a custom TypeConverterRegistry
 * ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", 0, customRegistry);
 * }</pre>
 *
 * @see RowMapper
 * @see DefaultRowMapper
 * @see TypeConverterRegistry
 * @author Hansee Jimenez Perez
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ExcelProcessorFactory {

    private static final TypeConverterRegistry DEFAULT_REGISTRY = createDefaultRegistry();
    private static final RowMapper DEFAULT_ROW_MAPPER = new DefaultRowMapper(DEFAULT_REGISTRY);

    /**
     * Creates and populates a {@link TypeConverterRegistry} with all built-in converters.
     *
     * <p>Uses two-phase initialization: basic converters are registered first,
     * then {@link ListTypeConverter} is created with a reference to the registry
     * and registered last — resolving the circular dependency cleanly.
     *
     * <p>This method is public so users can obtain a pre-configured registry
     * and extend it with custom converters before passing it to a factory overload.
     *
     * @return a fully configured registry with all built-in type converters
     */
    public static TypeConverterRegistry createDefaultRegistry() {
        TypeConverterRegistry registry = new TypeConverterRegistry();

        // Phase 1: Register all basic type converters
        registry.register(String.class, new StringTypeConverter());
        registry.register(Integer.class, new IntegerTypeConverter());
        registry.register(Long.class, new LongTypeConverter());
        registry.register(Double.class, new DoubleTypeConverter());
        registry.register(Float.class, new FloatTypeConverter());
        registry.register(Boolean.class, new BooleanTypeConverter());
        registry.register(BigDecimal.class, new BigDecimalTypeConverter());
        registry.register(LocalDate.class, new LocalDateTypeConverter());

        // Phase 2: Register ListTypeConverter with registry reference
        registry.registerRaw(List.class, new ListTypeConverter(registry));
        return registry;
    }

    // ── Reader factory methods ──────────────────────────────────────────

    /**
     * Creates a reader for the specified sheet by its zero-based index.
     *
     * @param filePath    path to the Excel file
     * @param sheetNumber zero-based sheet index
     * @return a configured {@link ExcelReader} instance
     */
    public static ExcelReader createReader(String filePath, int sheetNumber) {
        return new ExcelReader(filePath, sheetNumber, DEFAULT_ROW_MAPPER);
    }

    /**
     * Creates a reader for the specified sheet by its name.
     *
     * @param filePath  path to the Excel file
     * @param sheetName the sheet name
     * @return a configured {@link ExcelReader} instance
     */
    public static ExcelReader createReader(String filePath, String sheetName) {
        return new ExcelReader(filePath, sheetName, DEFAULT_ROW_MAPPER);
    }

    /**
     * Creates a reader for the specified sheet by its zero-based index
     * with a custom {@link RowMapper}.
     *
     * @param filePath    path to the Excel file
     * @param sheetNumber zero-based sheet index
     * @param rowMapper   the mapping strategy to use
     * @return a configured {@link ExcelReader} instance
     */
    public static ExcelReader createReader(String filePath, int sheetNumber, RowMapper rowMapper) {
        return new ExcelReader(filePath, sheetNumber, rowMapper);
    }

    /**
     * Creates a reader for the specified sheet by its name
     * with a custom {@link RowMapper}.
     *
     * @param filePath  path to the Excel file
     * @param sheetName the sheet name
     * @param rowMapper the mapping strategy to use
     * @return a configured {@link ExcelReader} instance
     */
    public static ExcelReader createReader(String filePath, String sheetName, RowMapper rowMapper) {
        return new ExcelReader(filePath, sheetName, rowMapper);
    }

    /**
     * Creates a reader for the specified sheet by its zero-based index
     * with a custom {@link TypeConverterRegistry}.
     *
     * @param filePath    path to the Excel file
     * @param sheetNumber zero-based sheet index
     * @param registry    the custom type converter registry
     * @return a configured {@link ExcelReader} instance
     */
    public static ExcelReader createReader(String filePath, int sheetNumber, TypeConverterRegistry registry) {
        return new ExcelReader(filePath, sheetNumber, new DefaultRowMapper(registry));
    }

    /**
     * Creates a reader for the specified sheet by its name
     * with a custom {@link TypeConverterRegistry}.
     *
     * @param filePath  path to the Excel file
     * @param sheetName the sheet name
     * @param registry  the custom type converter registry
     * @return a configured {@link ExcelReader} instance
     */
    public static ExcelReader createReader(String filePath, String sheetName, TypeConverterRegistry registry) {
        return new ExcelReader(filePath, sheetName, new DefaultRowMapper(registry));
    }

    // ── Writer factory methods ──────────────────────────────────────────

    /**
     * Creates a writer that copies the source workbook and writes changes to a destination file.
     *
     * @param filePath      path to the source Excel file
     * @param sheetNumber   zero-based sheet index to target
     * @param finalFilePath path where the modified copy will be saved
     * @return a configured {@link ExcelWriter} instance
     */
    public static ExcelWriter createWriter(String filePath, int sheetNumber, String finalFilePath) {
        return new ExcelWriter(filePath, sheetNumber, finalFilePath, DEFAULT_ROW_MAPPER);
    }

    /**
     * Creates a writer that copies the source workbook and writes changes to a destination file.
     *
     * @param filePath      path to the source Excel file
     * @param sheetName     the sheet name to target
     * @param finalFilePath path where the modified copy will be saved
     * @return a configured {@link ExcelWriter} instance
     */
    public static ExcelWriter createWriter(String filePath, String sheetName, String finalFilePath) {
        return new ExcelWriter(filePath, sheetName, finalFilePath, DEFAULT_ROW_MAPPER);
    }

    /**
     * Creates a writer with a custom {@link RowMapper} strategy.
     *
     * @param filePath      path to the source Excel file
     * @param sheetNumber   zero-based sheet index to target
     * @param finalFilePath path where the modified copy will be saved
     * @param rowMapper     the mapping strategy to use
     * @return a configured {@link ExcelWriter} instance
     */
    public static ExcelWriter createWriter(String filePath, int sheetNumber, String finalFilePath, RowMapper rowMapper) {
        return new ExcelWriter(filePath, sheetNumber, finalFilePath, rowMapper);
    }

    /**
     * Creates a writer with a custom {@link RowMapper} strategy.
     *
     * @param filePath      path to the source Excel file
     * @param sheetName     the sheet name to target
     * @param finalFilePath path where the modified copy will be saved
     * @param rowMapper     the mapping strategy to use
     * @return a configured {@link ExcelWriter} instance
     */
    public static ExcelWriter createWriter(String filePath, String sheetName, String finalFilePath, RowMapper rowMapper) {
        return new ExcelWriter(filePath, sheetName, finalFilePath, rowMapper);
    }

    /**
     * Creates a writer with a custom {@link TypeConverterRegistry}.
     *
     * @param filePath      path to the source Excel file
     * @param sheetNumber   zero-based sheet index to target
     * @param finalFilePath path where the modified copy will be saved
     * @param registry      the custom type converter registry
     * @return a configured {@link ExcelWriter} instance
     */
    public static ExcelWriter createWriter(String filePath, int sheetNumber, String finalFilePath, TypeConverterRegistry registry) {
        return new ExcelWriter(filePath, sheetNumber, finalFilePath, new DefaultRowMapper(registry));
    }

    /**
     * Creates a writer with a custom {@link TypeConverterRegistry}.
     *
     * @param filePath      path to the source Excel file
     * @param sheetName     the sheet name to target
     * @param finalFilePath path where the modified copy will be saved
     * @param registry      the custom type converter registry
     * @return a configured {@link ExcelWriter} instance
     */
    public static ExcelWriter createWriter(String filePath, String sheetName, String finalFilePath, TypeConverterRegistry registry) {
        return new ExcelWriter(filePath, sheetName, finalFilePath, new DefaultRowMapper(registry));
    }
}

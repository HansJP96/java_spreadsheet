# ExcelFlow - AI Agent Context

**Author:** Hansee Jimenez Perez

## 1. System Overview
Java 18 library built on Apache POI for reading and writing `.xlsx` files. Maps Excel rows to/from POJOs via the `@ExcelMapper` annotation. Package root: `org.excelflow`.

### Architecture
The architecture follows **Composition over Inheritance** with the **Strategy** pattern for extensibility:

- **`ExcelProcessor`** (abstract base): workbook loading, sheet resolution via `SheetReference` sealed interface, header parsing, row/cell reading. Delegates POJO mapping to an injected `RowMapper` strategy.
- **`ExcelReader`**: reads sheets as `List<LinkedHashMap>` or `List<T>` mapped POJOs. Closes workbook after reading.
- **`ExcelWriter`**: creates an in-memory copy of the source workbook, applies modifications, saves to a destination path. Supports column, row, and object-based updates.
- **`ExcelProcessorFactory`**: static factory — sole entry point for creating `ExcelReader` / `ExcelWriter` instances. Wires `DefaultRowMapper` with a `TypeConverterRegistry` by default; overloads accept custom `RowMapper` or `TypeConverterRegistry`.
- **`@ExcelMapper(header, format, separator)`**: field-level annotation mapping a Java field to an Excel column header. Optional `format` for types requiring a pattern (e.g., `LocalDate`, `BigDecimal`). Optional `separator` (default `","`) for `List<?>` fields.

#### Strategy: RowMapper
- **`RowMapper`** (interface, `core.mapper`): defines bidirectional conversion between POJOs and `Map<String, String>`. Decoupled from POI types.
- **`DefaultRowMapper`** (implementation): uses reflection + `@ExcelMapper` annotations. Delegates value conversion to a `TypeConverterRegistry`. Accumulates all field conversion errors and throws a single `RowMappingException` at the end.

#### Strategy: TypeConverter & Registry
- **`TypeConverter<T>`** (interface, `core.mapper`): converts between raw `String` cell values and a specific Java type. Each implementation handles exactly one target type.
- **`ConversionContext`** (record, `core.mapper`): immutable context carrying `rawValue`, `targetType`, `genericType`, `fieldName`, `format`, `separator`.
- **`TypeConverterRegistry`** (class, `core.mapper`): maps `Class<T>` → `TypeConverter<T>`. Throws `TypeConversionException` if no converter is registered for a type.
- **Built-in converters** (`core.mapper.converter`):
  - `StringTypeConverter` — pass-through for `String`
  - `IntegerTypeConverter` — `Integer.valueOf()`
  - `LongTypeConverter` — `Long.valueOf()`
  - `DoubleTypeConverter` — `Double.valueOf()`
  - `FloatTypeConverter` — `Float.valueOf()`
  - `BooleanTypeConverter` — strict `"true"`/`"false"` (case-insensitive)
  - `BigDecimalTypeConverter` — direct parse or `DecimalFormat` when `format` is provided
  - `LocalDateTypeConverter` — requires `format` in `@ExcelMapper`; throws if missing
  - `ListTypeConverter` — splits by `separator`, converts each element via the registry; reports errors with element index

### Key Design Decisions
- `SheetReference` is a sealed interface with `ByIndex` / `ByName` records for type-safe sheet resolution (no `instanceof Object` chains).
- `ExcelWriter.modifyData(List<T>)` uses reflection (same as reading), so model classes do NOT need to implement any interface — only `@ExcelMapper` annotations.
- `ExcelProcessor.initExcelProcessor()` only resolves sheets and headers; subclasses set `activeWorkbook` themselves before calling it.
- **Composition**: `ExcelProcessor` receives a `RowMapper` via constructor injection instead of implementing mapping logic inline. This allows swapping mapping strategies without modifying core classes.
- **TypeConverter extensibility**: `DefaultRowMapper` delegates to `TypeConverterRegistry`, which resolves the correct `TypeConverter<T>` per field type. Adding support for a new type is a matter of implementing `TypeConverter<T>` and registering it — no changes to `RowMapper`, `DefaultRowMapper`, or `ExcelProcessor`.
- **Two-phase registry initialization**: `ExcelProcessorFactory.createDefaultRegistry()` registers basic converters first, then creates `ListTypeConverter(registry)` — cleanly resolving the circular dependency where `ListTypeConverter` needs the registry to convert element types.
- **Error aggregation**: `DefaultRowMapper.toInstance()` accumulates all `FieldConversionException` instances and throws a single `RowMappingException` at the end, allowing users to identify all problematic fields in one attempt.
- **No primitive types**: Only wrapper/object types (`Integer`, `Long`, etc.) are supported. Primitive fields (`int`, `long`, etc.) are not registered in the converter registry and will produce a clear error.
- **No raw List types**: `List` without a type parameter (raw type) throws `TypeConversionException` — forces users to specify `List<ElementType>`.
- **Factory overloads**: `ExcelProcessorFactory` provides default (no extra args), custom `RowMapper`, and custom `TypeConverterRegistry` factory methods, maintaining backward compatibility.

## 2. Build & Test
- **Build**: `./gradlew build` (requires JDK 18+; set `JAVA_HOME` accordingly)
- **Test**: `./gradlew test`
- **Dependencies**: Apache POI 5.2.2, Commons Lang3 3.12.0, Lombok 1.18.26, JUnit 5.11.4, Mockito 5.14.2

## 3. Conventions
- **Language**: all code, Javadoc, comments, and error messages in English.
- **Error messages**: externalized in `src/main/resources/messages.properties` with keys like `error.read.file`, `error.conversion.value`. Resolved via `MessageUtils.getMessage(key, params...)`.
- **Exceptions**: all extend `ExcelException` (unchecked). Hierarchy: `ExcelReadException`, `ExcelWriteException`, `SheetException` (with `ColumnException`/`RowException`), `ExcelInstanceException` (with `ReadHeaderValueException`/`WriteHeaderValueException`), `TypeConversionException`, `FieldConversionException`, `RowMappingException`.
- **Reflection**: `ReflectionUtils` uses `MethodHandles` for field access (`getInstanceValue`, `getInstanceRawValue`, `setInstanceValue`). `FieldUtils` (Commons Lang) for annotation scanning.
- **Strategy injection**: `RowMapper` is injected via constructor in `ExcelProcessor`. `DefaultRowMapper` is the standard implementation backed by `TypeConverterRegistry`. Custom mappers or registries can be passed through `ExcelProcessorFactory` overloads.
- **Testing**: Mockito for unit tests mocking POI classes; real `.xlsx` files in `src/test/resources/` for integration tests. Shared constants in `TestConstants` and `TestData` classes (package `org.excelflow.models`). New converter tests in `org.excelflow.core.mapper.converter`.

## 4. Key Files
- `src/main/java/org/excelflow/core/ExcelProcessor.java` — core logic + `SheetReference`
- `src/main/java/org/excelflow/core/ExcelProcessorFactory.java` — public API entry point + registry initialization
- `src/main/java/org/excelflow/core/mapper/RowMapper.java` — Strategy interface for POJO mapping
- `src/main/java/org/excelflow/core/mapper/DefaultRowMapper.java` — Reflection-based mapper with error aggregation
- `src/main/java/org/excelflow/core/mapper/TypeConverter.java` — Type conversion strategy interface
- `src/main/java/org/excelflow/core/mapper/TypeConverterRegistry.java` — Registry mapping types to converters
- `src/main/java/org/excelflow/core/mapper/ConversionContext.java` — Immutable conversion metadata record
- `src/main/java/org/excelflow/core/mapper/converter/` — All built-in TypeConverter implementations
- `src/main/java/org/excelflow/annotations/ExcelMapper.java` — mapping annotation with format/separator
- `src/main/java/org/excelflow/utils/ReflectionUtils.java` — field access via MethodHandles
- `src/main/java/org/excelflow/exceptions/core/TypeConversionException.java` — converter-level error
- `src/main/java/org/excelflow/exceptions/core/FieldConversionException.java` — field-level error
- `src/main/java/org/excelflow/exceptions/core/RowMappingException.java` — aggregated row-level error
- `src/main/resources/messages.properties` — error messages
- `src/test/resources/base/test_correct.xlsx` — test fixture (4 sheets: Sheet0-blank, Sheet1-data, Sheet2-empty cells, Sheet3-null rows)

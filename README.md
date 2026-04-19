# ExcelFlow

A high-level Java framework built on top of [Apache POI](https://poi.apache.org/) for reading and writing `.xlsx` Excel files. ExcelFlow simplifies mapping Excel rows to Java objects using annotations, making it easy to integrate spreadsheet operations into any Java project.

## Author

**Hansee Jimenez Perez**

## Features

- **Read Excel data** as `List<Map<String, String>>` or mapped directly to POJOs.
- **Write/update Excel data** by column, by row, or from annotated model objects.
- **Annotation-based mapping** with `@ExcelMapper(header = "Column Name")` — no interfaces to implement.
- **Automatic type conversion** — fields are converted to their declared Java type (`Integer`, `Double`, `BigDecimal`, `LocalDate`, `List<?>`, etc.).
- **Error aggregation** — all field conversion errors are collected and reported in a single exception.
- **Non-destructive writes** — modifications are applied to an in-memory copy; the original file is never altered.
- **Custom exception hierarchy** with descriptive, externalized error messages.

## Requirements

- **Java 18** or higher
- **Gradle** (wrapper included)

## Installation

```bash
git clone <repository-url>
cd excel
./gradlew build
```

## Quick Start

### 1. Define a model

Annotate your POJO fields with `@ExcelMapper` to map them to Excel column headers:

```java
import org.excelflow.annotations.ExcelMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class User {

    @ExcelMapper(header = "username")
    private String username;

    @ExcelMapper(header = "email")
    private String email;

    @ExcelMapper(header = "age")
    private Integer age;

    @ExcelMapper(header = "salary", format = "#,##0.00")
    private BigDecimal salary;

    @ExcelMapper(header = "birthdate", format = "dd/MM/yyyy")
    private LocalDate birthdate;

    @ExcelMapper(header = "tags", separator = ";")
    private List<String> tags;

    // Getters, setters, and no-arg constructor required
}
```

**Supported field types:** `String`, `Integer`, `Long`, `Double`, `Float`, `Boolean`, `BigDecimal`, `LocalDate`, `List<?>`.
- Use `format` for `BigDecimal` (optional) and `LocalDate` (required).
- Use `separator` for `List<?>` fields (defaults to `","`).

### 2. Read data

```java
import org.excelflow.core.ExcelProcessorFactory;
import org.excelflow.core.ExcelReader;

// By sheet name
ExcelReader reader = ExcelProcessorFactory.createReader("users.xlsx", "Sheet1");
List<User> users = reader.getSheetData(User.class);

// Or read as raw maps (no model class needed)
ExcelReader reader = ExcelProcessorFactory.createReader("users.xlsx", 0);
List<LinkedHashMap<String, String>> data = reader.getSheetData();
```

### 3. Write data

```java
import org.excelflow.core.ExcelProcessorFactory;
import org.excelflow.core.ExcelWriter;

ExcelWriter writer = ExcelProcessorFactory.createWriter("source.xlsx", "Sheet1", "output.xlsx");

// Update a single column
writer.modifyColumnData("username", "alice", "bob", "charlie");

// Update a specific row (row 1 = first data row)
writer.modifyRowData(1, Map.of("username", "newUser", "email", "new@email.com"));

// Update from model objects (symmetric with reading)
List<User> updatedUsers = List.of(user1, user2, user3);
writer.modifyData(updatedUsers);
```

## Project Structure

```
src/main/java/org/excelflow/
├── annotations/
│   └── ExcelMapper.java            # Field-to-column mapping annotation (header, format, separator)
├── core/
│   ├── ExcelProcessor.java         # Abstract base (workbook, sheet, header logic)
│   ├── ExcelReader.java            # Read operations
│   ├── ExcelWriter.java            # Write/update operations
│   ├── ExcelProcessorFactory.java  # Factory entry point + registry initialization
│   └── mapper/                     # Strategy pattern for POJO mapping
│       ├── RowMapper.java          # Strategy interface (POJO ↔ Map)
│       ├── DefaultRowMapper.java   # Reflection-based implementation with error aggregation
│       ├── TypeConverter.java      # Type conversion strategy interface
│       ├── TypeConverterRegistry.java # Registry mapping Class<T> → TypeConverter<T>
│       ├── ConversionContext.java   # Immutable conversion metadata record
│       └── converter/              # Built-in TypeConverter implementations
│           ├── StringTypeConverter.java
│           ├── IntegerTypeConverter.java
│           ├── LongTypeConverter.java
│           ├── DoubleTypeConverter.java
│           ├── FloatTypeConverter.java
│           ├── BooleanTypeConverter.java
│           ├── BigDecimalTypeConverter.java
│           ├── LocalDateTypeConverter.java
│           └── ListTypeConverter.java
├── exceptions/
│   ├── ExcelException.java         # Base exception
│   ├── core/                       # ExcelReadException, ExcelWriteException, SheetException,
│   │                               # TypeConversionException, FieldConversionException, RowMappingException
│   └── utils/                      # ExcelInstanceException
├── utils/
│   ├── MessageUtils.java           # Error message resolution
│   └── ReflectionUtils.java        # Field access via MethodHandles
└── resources/
    └── messages.properties         # Externalized error messages
```

## Architecture

ExcelFlow uses **Composition over Inheritance** with the **Strategy** pattern:

- `ExcelProcessor` delegates POJO mapping to an injected `RowMapper` strategy.
- `DefaultRowMapper` handles `@ExcelMapper` annotation scanning via reflection. Accumulates all conversion errors per row and throws a single `RowMappingException`.
- `TypeConverter<T>` defines per-type conversion. A `TypeConverterRegistry` maps each Java type to its converter. Built-in converters cover `String`, `Integer`, `Long`, `Double`, `Float`, `Boolean`, `BigDecimal`, `LocalDate`, and `List<?>`.
- `ExcelProcessorFactory` wires the default registry and mapper automatically; custom `RowMapper` or `TypeConverterRegistry` can be injected via overloaded factory methods.

```java
// Default usage (uses DefaultRowMapper + built-in TypeConverterRegistry internally)
ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", "Sheet1");

// Custom mapper injection
RowMapper customMapper = new MyCustomRowMapper();
ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", 0, customMapper);

// Custom TypeConverterRegistry injection (extend with your own types)
TypeConverterRegistry registry = ExcelProcessorFactory.createDefaultRegistry();
registry.register(MyCustomType.class, new MyCustomTypeConverter());
ExcelReader reader = ExcelProcessorFactory.createReader("data.xlsx", 0, registry);
```

## Building & Testing

```bash
# Build the project
./gradlew build

# Run tests only
./gradlew test
```

> **Note:** Ensure `JAVA_HOME` points to a JDK 18+ installation.

## License

*To be defined by the project owner.*


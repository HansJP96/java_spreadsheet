---
name: design-pattern-refactoring
description: "Guides refactoring of Java code from inheritance-heavy designs to flexible architectures using Strategy, Composition, and Builder patterns. Use this skill when the user mentions refactoring, architecture improvement, decoupling, scalability, pattern migration, replacing inheritance with composition, introducing Strategy or Builder patterns, or making a codebase extensible for future formats/types. Also trigger when discussing interface extraction, dependency injection without frameworks, or sealed interface hierarchies."
---

# Design Pattern Refactoring Skill

Refactor Java projects from rigid inheritance-based designs to flexible, composable architectures using established GoF patterns. This skill focuses on three complementary patterns that work together.

## When to Apply

Use this skill when a codebase exhibits one or more of these smells:

- **God class**: A single abstract base handles too many responsibilities (I/O, mapping, validation, formatting).
- **Inheritance for code reuse**: Subclasses extend a base solely to inherit utility methods, not to specialize behavior.
- **Format lock-in**: The architecture cannot support a new data format (CSV, JSON) without modifying core classes.
- **Type rigidity**: All values flow through `String` with no extension point for typed conversion.

## Pattern 1: Strategy

### Intent
Define a family of algorithms (e.g., mapping, conversion), encapsulate each one, and make them interchangeable. The client code depends on the interface, not the implementation.

### How to Apply in Java 18+

1. **Identify the varying behavior**: Look for methods that perform a specific algorithm that might need alternatives (e.g., reflection-based mapping vs. manual mapping).

2. **Extract an interface** with a single clear responsibility:
   ```java
   /**
    * Strategy interface for converting between POJOs and header-value maps.
    * Implementations define HOW the mapping happens (reflection, manual, code-gen).
    *
    * @param <T> the model type
    */
   public interface RowMapper<T> {
       T toInstance(Class<T> modelClass, Map<String, String> rowData);
       Map<String, String> toRowMap(T instance);
   }
   ```

3. **Implement the default strategy** by moving existing logic into a concrete class:
   ```java
   public class ReflectionRowMapper<T> implements RowMapper<T> {
       // Move the body of getRowAsInstance / getInstanceAsRowMap here
   }
   ```

4. **Inject the strategy** into the consumer class via constructor parameter:
   ```java
   public abstract class ExcelProcessor {
       protected final RowMapper<?> rowMapper;
       
       protected ExcelProcessor(String path, SheetReference ref, RowMapper<?> rowMapper) {
           this.rowMapper = rowMapper;
       }
   }
   ```

5. **Wire through the factory**:
   ```java
   public static ExcelReader createReader(String path, int sheet) {
       return new ExcelReader(path, sheet, new ReflectionRowMapper<>());
   }
   ```

### Key Rules
- The Strategy interface MUST be generic when the algorithm works with parameterized types.
- The Strategy implementation MUST be stateless — do not store request-scoped data as fields.
- The factory decides which strategy to inject; the consumer does not instantiate strategies.

---

## Pattern 2: Composition over Inheritance

### Intent
Replace "is-a" relationships (inheritance) with "has-a" relationships (composition). A class delegates behavior to collaborators instead of inheriting it from a base class.

### How to Apply

1. **Identify inherited responsibilities**: List every method in the abstract base class. Group them by responsibility:
   - Group A: Workbook I/O (load, close, save)
   - Group B: Sheet/header resolution
   - Group C: Cell reading/writing
   - Group D: POJO mapping (Strategy candidate)

2. **Determine what stays in the base vs. what gets extracted**:
   - Groups A–C are POI-specific and tightly related → they can remain in `ExcelProcessor` as the *engine*.
   - Group D varies independently → extract to a Strategy (`RowMapper`).

3. **Inject extracted components** via constructor:
   ```java
   protected ExcelProcessor(String path, SheetReference ref, RowMapper<?> mapper) {
       this.rowMapper = mapper;
       // ...
   }
   ```

4. **Subclasses remain thin**: They only orchestrate (load workbook → init → delegate).

### When NOT to Over-Extract
- If a responsibility is used by ALL subclasses identically and has no foreseeable variants, keep it in the base class. Premature extraction creates unnecessary indirection.
- The goal is **strategic extraction**: only extract what is likely to vary.

---

## Pattern 3: Builder (Fluent Configuration)

### Intent
Separate the construction of a complex object from its representation, allowing the same construction process to create different configurations.

### How to Apply

1. **Identify configuration complexity**: If a factory method accumulates more than 3 parameters, or if users need to optionally customize internal components, a Builder is warranted.

2. **Design the Builder**:
   ```java
   public class ExcelFlowBuilder {
       private String filePath;
       private SheetReference sheetRef;
       private RowMapper<?> rowMapper = new ReflectionRowMapper<>(); // sensible default

       public ExcelFlowBuilder file(String path) { this.filePath = path; return this; }
       public ExcelFlowBuilder sheet(int index) { this.sheetRef = new SheetReference.ByIndex(index); return this; }
       public ExcelFlowBuilder sheet(String name) { this.sheetRef = new SheetReference.ByName(name); return this; }
       public ExcelFlowBuilder mapper(RowMapper<?> mapper) { this.rowMapper = mapper; return this; }

       public ExcelReader buildReader() { return new ExcelReader(filePath, sheetRef, rowMapper); }
       public ExcelWriter buildWriter(String dest) { return new ExcelWriter(filePath, sheetRef, rowMapper, dest); }
   }
   ```

3. **Preserve backward compatibility**: Keep the existing `ExcelProcessorFactory` methods, but implement them internally using the Builder.

### When to Introduce a Builder
- When a Factory method exceeds 3 parameters.
- When you need optional/customizable components (custom mapper, custom converter).
- When future formats (CSV) will require different construction sequences.

---

## Scalability Extension Point: TypeConverter & Registry (Implemented)

The project now uses a per-type converter strategy instead of a single global converter:

```java
/**
 * Converts between the raw String cell value and a specific Java type T.
 * Each implementation handles exactly one target type.
 */
public interface TypeConverter<T> {
    T fromString(ConversionContext context);
    String toString(T value);
}
```

A `TypeConverterRegistry` maps `Class<T>` → `TypeConverter<T>` and is injected into `DefaultRowMapper`:

```java
public class DefaultRowMapper implements RowMapper {
    private final TypeConverterRegistry typeConverterRegistry;
    
    // In toInstance(): registry.resolve(field.getType()).fromString(context)
    // In toRowMap():   registry.resolve(field.getType()).toString(rawValue)
}
```

Adding support for a new type is a matter of:
1. Implementing `TypeConverter<T>` for the new type
2. Registering it in a `TypeConverterRegistry` instance
3. Passing the registry to `ExcelProcessorFactory.createReader(..., registry)`

No changes to `RowMapper`, `DefaultRowMapper`, `ExcelProcessor`, or any other class.

Built-in converters: `String`, `Integer`, `Long`, `Double`, `Float`, `Boolean`, `BigDecimal`, `LocalDate`, `List<?>`.

The `@ExcelMapper` annotation supports `format` (for `BigDecimal`/`LocalDate`) and `separator` (for `List<?>`) attributes.

---

## Refactoring Checklist

Before refactoring, verify:
- [ ] All existing tests pass (green baseline)
- [ ] You understand every public method signature (these are your contracts)

During refactoring:
- [ ] Extract Strategy interface with clear generic bounds
- [ ] Move algorithm body to concrete Strategy implementation
- [ ] Inject Strategy via constructor (not setter — enforce immutability)
- [ ] Update Factory to wire dependencies
- [ ] Keep subclasses thin (orchestration only)

After refactoring:
- [ ] ALL existing tests still pass without modification to assertions
- [ ] New Strategy classes have their own unit tests
- [ ] Documentation (AGENTS.md, README.md) reflects the new architecture
- [ ] No `instanceof` checks on Strategy implementations in consumer code

## Anti-Patterns to Avoid

1. **Strategy Explosion**: Don't create a Strategy for every single method. Only extract what *varies*.
2. **Leaky Abstraction**: The Strategy interface should not expose POI types (`Cell`, `Row`). It works with domain types (`Map<String, String>`, POJOs).
3. **Constructor Telescope**: If injecting more than 3 collaborators, use a Builder or a configuration record.
4. **Breaking Public API**: Existing `ExcelProcessorFactory` methods must continue to work. Add new overloads; don't remove old ones.


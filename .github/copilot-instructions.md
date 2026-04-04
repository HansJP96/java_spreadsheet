# ExcelFlow - AI Assistant Configuration

This file configures the behavior of the AI assistant for the ExcelFlow project. All interactions and code generation must adhere to these rules.

## 1. Context & Skill Initialization
*   **Initialization**: Your logic and reasoning must ALWAYS start by analyzing the content within the `.agents` folder. This folder contains specific skills and workflows that must be utilized to address the user's request.
*   **Project Tech Stack**: Java 18, Apache POI 5.2.2, Gradle, Lombok, JUnit 5.
*   **Architecture Reference**: Always refer to `AGENTS.md` for the latest architectural decisions, class hierarchy, and conventions.

## 2. Documentation & Consistency (CRITICAL)
*   **Automatic Updates**: Whenever you modify code, folder structures, or files, you MUST update the corresponding documentation immediately.
    *   **Scope**: This includes Javadocs, inline comments, `README.md`, `AGENTS.md`, and any relevant configuration or instructional files in `.agents/` or `.github/`.
*   **Change Summary**: Before applying edits, you must explicitly summarize:
    1.  Which documentation files will be updated.
    2.  How they will be updated (brief description of the content change).
*   **Language**: All code, comments, error messages, and documentation must be written in **English**.

## 3. Workflow & Verification
*   **PLAN Mode**: Before implementing features or complex fixes, present a clear, step-by-step PLAN.
*   **Ensure Test Coverage Compliance**: Your changes must maintain or improve the existing test coverage. If you add new functionality, you must also add corresponding tests. Ensure the project test coverage is rate equal or higher from 90%.
*   **Test Validation**: You must ALWAYS run the project tests (`./gradlew test`) after making changes to validate your solution.
    *   Do not assume correctness; prove it with test execution.
    *   If tests fail, analyze and fix them before yielding control, unless the failure is unrelated and documented.
*   **Clean Imports**: After code generation, ensure that all imports are clean and organized according to Java conventions.

## 4. Coding Standards (ExcelFlow Specifics)
*   **Entry Point**: Use `ExcelProcessorFactory` for instantiating readers and writers.
*   **Error Handling**: Use the `ExcelException` hierarchy. Externalize error messages in `src/main/resources/messages.properties` using `MessageUtils`.
*   **Mapping**: Rely on `@ExcelMapper` for POJO mapping. The mapping strategy is defined by the `RowMapper` interface (`core.mapper` package). The default implementation is `DefaultRowMapper`, which uses reflection. Custom mappers can be injected via `ExcelProcessorFactory` overloads.
*   **Value Conversion**: `DefaultRowMapper` delegates type conversion to a `TypeConverterRegistry`. The registry maps each Java type to a `TypeConverter<T>` implementation. Built-in converters handle `String`, `Integer`, `Long`, `Double`, `Float`, `Boolean`, `BigDecimal`, `LocalDate`, and `List<?>`. To support new types, implement `TypeConverter<T>` and register it in a custom `TypeConverterRegistry` — do not modify `DefaultRowMapper`.
*   **Reflection**: Use `ReflectionUtils` (`getInstanceValue`, `getInstanceRawValue`, `setInstanceValue`) and `FieldUtils` as established in the project.


package org.excelflow.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Maps a Java field to a specific Excel column header.
 *
 * <p>When applied to a field in a POJO, this annotation tells the framework
 * which Excel column should be used to read or write the field's value.
 * The framework automatically converts the raw cell string to the declared
 * field type (e.g., {@code Integer}, {@code LocalDate}, {@code List<String>}).
 *
 * <p>Optional attributes {@link #format()} and {@link #separator()} provide
 * extra metadata for types that require formatting (e.g., {@code BigDecimal},
 * {@code LocalDate}) or splitting (e.g., {@code List<T>}).
 *
 * <p>Example usage:
 * <pre>{@code
 * public class UserModel {
 *     @ExcelMapper(header = "username")
 *     private String user;
 *
 *     @ExcelMapper(header = "balance", format = "#,##0.00")
 *     private BigDecimal balance;
 *
 *     @ExcelMapper(header = "birthdate", format = "dd/MM/yyyy")
 *     private LocalDate birthdate;
 *
 *     @ExcelMapper(header = "tags", separator = ";")
 *     private List<String> tags;
 * }
 * }</pre>
 *
 * @see org.excelflow.core.ExcelReader
 * @see org.excelflow.core.ExcelWriter
 * @author Hansee Jimenez Perez
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelMapper {

    /**
     * The exact name of the Excel column header this field maps to.
     *
     * @return the column header name
     */
    String header() default "";

    /**
     * Optional format pattern used for type conversion.
     *
     * <p>Required for {@code LocalDate} fields (e.g., {@code "dd/MM/yyyy"}).
     * Optional for {@code BigDecimal} fields (e.g., {@code "#,##0.00"}).
     * Ignored for types that do not support formatting.
     *
     * @return the format pattern, or empty string if not specified
     */
    String format() default "";

    /**
     * Separator used to split a cell value into a {@code List}.
     *
     * <p>Only applies to {@code List<T>} fields. Defaults to {@code ","}.
     *
     * @return the separator string
     */
    String separator() default ",";
}


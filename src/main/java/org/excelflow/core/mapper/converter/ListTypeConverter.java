package org.excelflow.core.mapper.converter;

import org.excelflow.core.mapper.ConversionContext;
import org.excelflow.core.mapper.TypeConverter;
import org.excelflow.core.mapper.TypeConverterRegistry;
import org.excelflow.exceptions.core.TypeConversionException;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * {@link TypeConverter} for {@link List} fields with a parameterized element type.
 *
 * <p>Splits the raw cell value by the {@link ConversionContext#separator()}
 * and converts each element to the declared generic type (e.g., {@code List<Integer>}).
 *
 * <p>Raw {@code List} (without a type parameter) is <strong>not supported</strong>
 * and will throw a {@link TypeConversionException}.
 *
 * <p>Errors in individual elements are accumulated and reported with their
 * position index, allowing the user to identify all problematic values in
 * a single attempt.
 *
 * @see TypeConverterRegistry
 * @author Hansee Jimenez Perez
 */
public class ListTypeConverter implements TypeConverter<List<?>> {

    private final TypeConverterRegistry registry;

    /**
     * Creates a list converter backed by the given registry for element conversion.
     *
     * @param registry the registry used to resolve the element type converter
     */
    public ListTypeConverter(TypeConverterRegistry registry) {
        this.registry = registry;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<?> fromString(ConversionContext context) {
        if (context.rawValue() == null || context.rawValue().isBlank()) {
            return Collections.emptyList();
        }

        if (!(context.genericType() instanceof ParameterizedType parameterizedType)) {
            throw new TypeConversionException("error.conversion.list.raw.type", context.fieldName());
        }

        Class<?> elementType = (Class<?>) parameterizedType.getActualTypeArguments()[0];
        TypeConverter<Object> elementConverter = (TypeConverter<Object>) registry.resolve(elementType);

        String[] parts = context.rawValue().split(context.separator(), -1);
        List<Object> result = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < parts.length; i++) {
            try {
                ConversionContext elementContext = new ConversionContext(
                        parts[i].trim(),
                        elementType,
                        elementType,
                        context.fieldName(),
                        context.format(),
                        context.separator()
                );
                result.add(elementConverter.fromString(elementContext));
            } catch (TypeConversionException e) {
                errors.add(String.format("[index %d]: %s", i, e.getMessage()));
            }
        }

        if (!errors.isEmpty()) {
            String errorDetail = String.join("; ", errors);
            throw new TypeConversionException("error.conversion.list.elements",
                    context.fieldName(), errorDetail);
        }

        return result;
    }

    @Override
    public String toString(List<?> value) {
        if (value == null) {
            return null;
        }
        return value.stream()
                .map(element -> element == null ? "" : element.toString())
                .collect(Collectors.joining(","));
    }
}


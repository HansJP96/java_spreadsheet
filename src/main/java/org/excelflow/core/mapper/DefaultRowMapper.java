package org.excelflow.core.mapper;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.excelflow.annotations.ExcelMapper;
import org.excelflow.exceptions.core.FieldConversionException;
import org.excelflow.exceptions.core.RowMappingException;
import org.excelflow.exceptions.core.TypeConversionException;
import org.excelflow.utils.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.*;

/**
 * Default {@link RowMapper} implementation that uses reflection and
 * {@link ExcelMapper} annotations to convert between POJOs and
 * header-value maps.
 *
 * <p>Delegates value conversion to a {@link TypeConverterRegistry}, which
 * resolves the appropriate {@link TypeConverter} based on the declared
 * field type. This makes the mapper extensible for any Java type without
 * modifying this class.
 *
 * <p>During {@link #toInstance(Class, Map)}, conversion errors are
 * <strong>accumulated</strong> across all fields. If any field fails,
 * a {@link RowMappingException} is thrown containing the complete list
 * of {@link FieldConversionException} instances — allowing the user to
 * identify all problematic fields in a single attempt.
 *
 * <p>This class is stateless and thread-safe. A single instance can be
 * shared across multiple processors.
 *
 * @see RowMapper
 * @see TypeConverter
 * @see TypeConverterRegistry
 * @author Hansee Jimenez Perez
 */
public class DefaultRowMapper implements RowMapper {

    private final TypeConverterRegistry typeConverterRegistry;

    /**
     * Creates a mapper with the given {@link TypeConverterRegistry}.
     *
     * @param typeConverterRegistry the registry containing all available type converters
     */
    public DefaultRowMapper(TypeConverterRegistry typeConverterRegistry) {
        this.typeConverterRegistry = typeConverterRegistry;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Scans the model class for fields annotated with {@link ExcelMapper},
     * matches them against the provided row data by header name, converts
     * each value to the declared field type via {@link TypeConverterRegistry},
     * and sets field values via {@link ReflectionUtils}.
     *
     * <p>All conversion errors are accumulated and thrown together in a
     * {@link RowMappingException} at the end of processing.
     */
    @Override
    public <T> T toInstance(Class<T> modelClass, Map<String, String> rowData) {
        T instance = ReflectionUtils.createClassInstance(modelClass);
        Field[] fields = FieldUtils.getFieldsWithAnnotation(modelClass, ExcelMapper.class);
        List<FieldConversionException> errors = new ArrayList<>();

        Arrays.stream(fields).forEach(classField -> {
            ExcelMapper annotation = Objects.requireNonNull(classField.getDeclaredAnnotation(ExcelMapper.class));
            String columnHeader = annotation.header();

            if (rowData.containsKey(columnHeader)) {
                try {
                    ConversionContext context = new ConversionContext(
                            rowData.get(columnHeader),
                            classField.getType(),
                            classField.getGenericType(),
                            classField.getName(),
                            annotation.format(),
                            annotation.separator()
                    );
                    TypeConverter<?> converter = typeConverterRegistry.resolve(classField.getType());
                    Object converted = converter.fromString(context);
                    ReflectionUtils.setInstanceValue(instance, classField, converted);
                } catch (TypeConversionException e) {
                    errors.add(new FieldConversionException(classField.getName(), e));
                }
            }
        });

        if (!errors.isEmpty()) {
            throw new RowMappingException(errors);
        }

        return instance;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Reads all fields annotated with {@link ExcelMapper} from the given
     * instance and builds a header-value map using
     * {@link ReflectionUtils#getInstanceRawValue} and the appropriate
     * {@link TypeConverter#toString(Object)}.
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> Map<String, String> toRowMap(T instance) {
        Map<String, String> rowMap = new LinkedHashMap<>();
        Field[] fields = FieldUtils.getFieldsWithAnnotation(instance.getClass(), ExcelMapper.class);
        Arrays.stream(fields).forEach(field -> {
            String header = Objects.requireNonNull(
                    field.getDeclaredAnnotation(ExcelMapper.class)).header();
            Object rawValue = ReflectionUtils.getInstanceRawValue(instance, field);
            TypeConverter<Object> converter = (TypeConverter<Object>) typeConverterRegistry.resolve(field.getType());
            rowMap.put(header, converter.toString(rawValue));
        });
        return rowMap;
    }
}

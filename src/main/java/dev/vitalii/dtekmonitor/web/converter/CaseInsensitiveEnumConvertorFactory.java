package dev.vitalii.dtekmonitor.web.converter;

import org.jspecify.annotations.NonNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;

import java.util.Locale;

@SuppressWarnings({"rawtypes", "unchecked"})
public class CaseInsensitiveEnumConvertorFactory implements ConverterFactory<String, Enum> {

    @NonNull
    @Override
    public <T extends Enum> Converter<String, ? extends T> getConverter(@NonNull Class<T> targetType) {
        return new StringToEnumConverter<>(targetType);
    }

    record StringToEnumConverter<T extends Enum>(Class<T> enumType) implements Converter<String, T> {

        @Override
        public T convert(String source) {
            final String normalized = source.strip();

            if (normalized.isEmpty()) {
                return null;
            }

            return (T) Enum.valueOf(enumType, normalized.toUpperCase(Locale.ROOT));
        }
    }
}

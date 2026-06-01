package be.kdg.realestate.config;

import be.kdg.realestate.domain.PropertyType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

// Converts a request-parameter string to a PropertyType (null for blank/unknown values).
@Component
public class StringToPropertyTypeConverter implements Converter<String, PropertyType> {

    @Override
    public PropertyType convert(String source) {
        if (source == null || source.trim().isEmpty()) {
            return null;
        }
        try {
            return PropertyType.valueOf(source.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
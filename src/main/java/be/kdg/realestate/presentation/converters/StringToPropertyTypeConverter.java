package be.kdg.realestate.presentation.converters;

import be.kdg.realestate.business.domain.Enums.PropertyType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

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
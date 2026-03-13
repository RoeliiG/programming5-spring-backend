package be.kdg.realestate.presentation.dto;

import be.kdg.realestate.business.domain.Enums.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreatePropertyDto(
        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title must be at most 100 characters")
        String title,

        @Positive(message = "Price must be greater than zero")
        double price,

        @Positive(message = "Size must be greater than zero")
        int sizeSqM,

        @NotNull(message = "Property type is required")
        PropertyType propertyType,

        boolean available,

        String imageUrl
) {
}

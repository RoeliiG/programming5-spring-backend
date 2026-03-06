package be.kdg.realestate.presentation.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdatePropertyDto(
        @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
        String title,

        @Positive(message = "Price must be greater than zero")
        Double price,

        @Positive(message = "Size must be greater than zero")
        Integer sizeSqM,

        Boolean available,

        String imageUrl
) {
}

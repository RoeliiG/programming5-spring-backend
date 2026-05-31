package be.kdg.realestate.presentation.dto;

import be.kdg.realestate.business.domain.Enums.AgentType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateAgentDto(
        @NotBlank(message = "Name is required")
        String name,

        @PositiveOrZero(message = "Years of experience cannot be negative")
        int yearsExperience,

        @DecimalMin(value = "0.0", message = "Rating must be at least 0")
        @DecimalMax(value = "5.0", message = "Rating must be at most 5")
        double rating,

        @NotNull(message = "Agent type is required")
        AgentType agentType,

        boolean active,

        // Empty, or a real http(s) URL — blocks javascript:/data: URIs.
        @Pattern(regexp = "^$|^https?://.*", message = "Photo URL must start with http:// or https://")
        String photoUrl
) {
}

package be.kdg.realestate.presentation.dto;

import java.time.LocalDate;

public record PropertyDto(int id, String title, LocalDate listingDate, double price, int sizeSqM,
                          String propertyType, boolean available, String imageUrl, boolean luxury) {
}

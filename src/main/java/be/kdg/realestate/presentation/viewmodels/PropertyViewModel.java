package be.kdg.realestate.presentation.viewmodels;

import be.kdg.realestate.business.domain.Property;
import be.kdg.realestate.business.domain.Enums.PropertyType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class PropertyViewModel {

    private Integer id;

    @NotBlank(message = "{property.title.required}")
    @Size(min = 3, max = 100, message = "{property.title.size}")
    private String title;

    @NotNull(message = "{property.date.required}")
    @PastOrPresent(message = "{property.date.pastOrPresent}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate listingDate;

    @NotNull(message = "{property.price.required}")
    @DecimalMin(value = "1.0", message = "{property.price.min}")
    @DecimalMax(value = "100000000.0", message = "{property.price.max}")
    private Double price;

    @NotNull(message = "{property.size.required}")
    @Min(value = 1, message = "{property.size.min}")
    @Max(value = 10000, message = "{property.size.max}")
    private Integer sizeSqM;

    @NotNull(message = "{property.type.required}")
    private PropertyType propertyType;

    private Boolean available = true;

    @Pattern(regexp = "^(https?://.*|)$", message = "{property.imageUrl.pattern}")
    private String imageUrl;

    public PropertyViewModel() {
        this.available = true;
    }

    public PropertyViewModel(Integer id, String title, LocalDate listingDate,
                             Double price, Integer sizeSqM, PropertyType propertyType,
                             Boolean available, String imageUrl) {
        this.id = id;
        this.title = title;
        this.listingDate = listingDate;
        this.price = price;
        this.sizeSqM = sizeSqM;
        this.propertyType = propertyType;
        this.available = available;
        this.imageUrl = imageUrl;
    }

    public Property toDomain() {
        return new Property(
                this.id != null ? this.id : 0,
                this.title,
                this.listingDate,
                this.price != null ? this.price : 0.0,
                this.sizeSqM != null ? this.sizeSqM : 0,
                this.propertyType,
                this.available != null ? this.available : true,
                this.imageUrl
        );
    }

    public static PropertyViewModel fromDomain(Property property) {
        return new PropertyViewModel(
                property.getId(),
                property.getTitle(),
                property.getListingDate(),
                property.getPrice(),
                property.getSizeSqM(),
                property.getPropertyType(),
                property.isAvailable(),
                property.getImageUrl()
        );
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getListingDate() {
        return listingDate;
    }

    public void setListingDate(LocalDate listingDate) {
        this.listingDate = listingDate;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getSizeSqM() {
        return sizeSqM;
    }

    public void setSizeSqM(Integer sizeSqM) {
        this.sizeSqM = sizeSqM;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
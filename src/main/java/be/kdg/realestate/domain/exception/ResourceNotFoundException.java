package be.kdg.realestate.domain.exception;

public class ResourceNotFoundException extends RealEstateException {

    private final String resourceType;
    private final int resourceId;

    public ResourceNotFoundException(String resourceType, int resourceId) {
        super(String.format("%s with ID %d not found", resourceType, resourceId), "RESOURCE_NOT_FOUND");
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public String getResourceType() {
        return resourceType;
    }

    public int getResourceId() {
        return resourceId;
    }
}
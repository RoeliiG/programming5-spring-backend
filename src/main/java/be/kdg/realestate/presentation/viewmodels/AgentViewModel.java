package be.kdg.realestate.presentation.viewmodels;

import be.kdg.realestate.business.domain.Agent;
import be.kdg.realestate.business.domain.Enums.AgentType;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class AgentViewModel {

    private Integer id;

    @NotBlank(message = "{agent.name.required}")
    @Size(min = 2, max = 100, message = "{agent.name.size}")
    private String name;

    @NotNull(message = "{agent.hireDate.required}")
    @PastOrPresent(message = "{agent.hireDate.pastOrPresent}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate hireDate;

    @NotNull(message = "{agent.experience.required}")
    @Min(value = 0, message = "{agent.experience.min}")
    @Max(value = 50, message = "{agent.experience.max}")
    private Integer yearsExperience;

    @NotNull(message = "{agent.rating.required}")
    @DecimalMin(value = "0.0", inclusive = true, message = "{agent.rating.min}")
    @DecimalMax(value = "5.0", inclusive = true, message = "{agent.rating.max}")
    private Double rating;

    @NotNull(message = "{agent.type.required}")
    private AgentType agentType;

    private Boolean active = true;

    @Pattern(regexp = "^(https?://.*|)$", message = "{agent.photoUrl.pattern}")
    private String photoUrl;

    public AgentViewModel() {
        this.active = true;
    }

    public AgentViewModel(Integer id, String name, LocalDate hireDate,
                          Integer yearsExperience, Double rating,
                          AgentType agentType, Boolean active, String photoUrl) {
        this.id = id;
        this.name = name;
        this.hireDate = hireDate;
        this.yearsExperience = yearsExperience;
        this.rating = rating;
        this.agentType = agentType;
        this.active = active;
        this.photoUrl = photoUrl;
    }

    public Agent toDomain() {
        return new Agent(
                this.id != null ? this.id : 0,
                this.name,
                this.hireDate,
                this.yearsExperience != null ? this.yearsExperience : 0,
                this.rating != null ? this.rating : 0.0,
                this.agentType,
                this.active != null ? this.active : true,
                this.photoUrl
        );
    }

    public static AgentViewModel fromDomain(Agent agent) {
        return new AgentViewModel(
                agent.getId(),
                agent.getName(),
                agent.getHireDate(),
                agent.getYearsExperience(),
                agent.getRating(),
                agent.getAgentType(),
                agent.isActive(),
                agent.getPhotoUrl()
        );
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Integer getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(Integer yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public AgentType getAgentType() {
        return agentType;
    }

    public void setAgentType(AgentType agentType) {
        this.agentType = agentType;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
}
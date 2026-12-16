package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id}.
 * Every field is optional. A field that is omitted (or null) keeps its
 * current value. techStackIds, when present, replaces the tech stack.
 */
public class PatchProjectRequestDTO {

    @Size(max = 150, message = "Project title must not exceed 150 characters")
    private String projectTitle;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private Long ownerId;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<Long> techStackIds;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
    }
}

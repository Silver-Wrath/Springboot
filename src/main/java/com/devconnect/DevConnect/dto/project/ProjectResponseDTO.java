package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Response body for project endpoints.
 * The owner is represented by ID and name only, and the tech stack by
 * skill names only. This keeps the JSON flat and avoids entity cycles.
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private Long ownerId;
    private String ownerName;
    private List<String> techStack;
    private String githubUrl;
    private int memberCount;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.projectId = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.githubUrl = project.getGithubUrl();
        response.createdAt = project.getCreatedAt();

        if (project.getOwner() != null) {
            response.ownerId = project.getOwner().getDeveloperId();
            response.ownerName = project.getOwner().getName();
        }

        response.techStack = new ArrayList<>();
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                response.techStack.add(skill.getName());
            }
            Collections.sort(response.techStack);
        }

        response.memberCount = project.getMembers() == null ? 0 : project.getMembers().size();

        return response;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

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

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        List<Project> projects = projectRepository.findAllByOrderByProjectIdAsc();

        List<ProjectResponseDTO> response = new ArrayList<>();
        for (Project project : projects) {
            response.add(ProjectResponseDTO.from(project));
        }
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<Project> projects = projectRepository.getProjectBySkill(skill);

        List<ProjectResponseDTO> response = new ArrayList<>();
        for (Project project : projects) {
            response.add(ProjectResponseDTO.from(project));
        }
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }

        List<Project> projects = projectRepository.getProjectsByDeveloperId(developerId);

        List<ProjectResponseDTO> response = new ArrayList<>();
        for (Project project : projects) {
            response.add(ProjectResponseDTO.from(project));
        }
        return response;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", request.getOwnerId()));

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStackIds()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", request.getOwnerId()));

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        // Full update: the sent tech stack replaces the old one.
        // If techStackIds is omitted, the tech stack is cleared.
        project.setTechStack(resolveSkills(request.getTechStackIds()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getOwnerId() != null) {
            Developer owner = developerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Developer", "id", request.getOwnerId()));
            project.setOwner(owner);
        }
        // A null techStackIds means "not sent", so the tech stack stays as it is.
        if (request.getTechStackIds() != null) {
            project.setTechStack(resolveSkills(request.getTechStackIds()));
        }

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    /**
     * Turns a list of skill IDs into Skill entities.
     * Fails with 404 if any ID does not exist.
     */
    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        List<Skill> skills = skillRepository.findAllById(uniqueIds);

        if (skills.size() != uniqueIds.size()) {
            Set<Long> foundIds = new HashSet<>();
            for (Skill skill : skills) {
                foundIds.add(skill.getId());
            }
            List<Long> missingIds = new ArrayList<>();
            for (Long id : uniqueIds) {
                if (!foundIds.contains(id)) {
                    missingIds.add(id);
                }
            }
            throw new ResourceNotFoundException("Skill", "id", missingIds);
        }

        return skills;
    }
}

package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<Developer> developers = developerRepository.findAllByOrderByDeveloperIdAsc();

        List<DeveloperResponseDTO> response = new ArrayList<>();
        for (Developer developer : developers) {
            response.add(DeveloperResponseDTO.from(developer));
        }
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        List<Developer> developers = developerRepository.getDeveloperBySkill(skill);

        List<DeveloperResponseDTO> response = new ArrayList<>();
        for (Developer developer : developers) {
            response.add(DeveloperResponseDTO.from(developer));
        }
        return response;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {

        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "A developer with the same email or phone number already exists");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        if (developerRepository.existsDuplicateForUpdate(
                request.getEmail(), request.getPhoneNumber(), developerId)) {
            throw new DuplicateResourceException(
                    "Another developer already uses this email or phone number");
        }

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        // Full update: the sent skill list replaces the old one.
        developer.setSkills(resolveSkills(request.getSkillIds()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        // Omitted fields keep their current value, so the duplicate check
        // uses the value the developer will have after the patch.
        String newEmail = request.getEmail() != null ? request.getEmail() : developer.getEmail();
        String newPhone = request.getPhoneNumber() != null ? request.getPhoneNumber() : developer.getPhoneNumber();

        if (developerRepository.existsDuplicateForUpdate(
                newEmail, newPhone, developerId)) {
            throw new DuplicateResourceException(
                    "Another developer already uses this email or phone number");
        }

        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        // A null skillIds means "not sent", so the skills stay as they are.
        if (request.getSkillIds() != null) {
            developer.setSkills(resolveSkills(request.getSkillIds()));
        }

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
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

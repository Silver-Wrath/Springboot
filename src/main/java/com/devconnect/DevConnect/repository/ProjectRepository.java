package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Skill-based project search on the techStack relationship.
     * DISTINCT avoids duplicate rows when the join matches more than one row.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> getProjectBySkill(@Param("skillName") String skill);

    /**
     * Projects for a developer: owned projects plus projects where the
     * developer is listed as a member. DISTINCT removes duplicates.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId " +
            "OR m.developer.developerId = :developerId")
    List<Project> getProjectsByDeveloperId(@Param("developerId") Long developerId);

    List<Project> findAllByOrderByProjectIdAsc();
}

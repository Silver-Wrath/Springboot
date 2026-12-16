package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods inherited from JpaRepository ─────────────────────
    // save, findById, findAll, deleteById, existsById, count, deleteAll

    // ─── Derived query methods ────────────────────────────────────
    Optional<Developer> findByEmail(String email);

    /**
     * SELECT COUNT(*) > 0 FROM developers WHERE email = ? OR phone_number = ?
     */
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    /**
     * Same duplicate check, but ignores one developer.
     * Used on update so a developer does not conflict with itself.
     * Written in JPQL because the derived name
     * existsByEmailOrPhoneNumberAndDeveloperIdNot binds the AND only to
     * the phone part (OR has lower precedence), so it wrongly matches
     * the developer's own row.
     */
    @Query("SELECT COUNT(d) > 0 FROM Developer d " +
            "WHERE (LOWER(d.email) = LOWER(:email) OR d.phoneNumber = :phoneNumber) " +
            "AND d.developerId <> :developerId")
    boolean existsDuplicateForUpdate(@Param("email") String email,
                                     @Param("phoneNumber") String phoneNumber,
                                     @Param("developerId") Long developerId);

    /**
     * Custom JPQL query for skill-based search.
     * JPQL uses entity class names and field names, not table/column names.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);

    List<Developer> findAllByOrderByDeveloperIdAsc();
}

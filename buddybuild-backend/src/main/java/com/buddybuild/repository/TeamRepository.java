package com.buddybuild.repository;

import com.buddybuild.entity.Team;
import com.buddybuild.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByStatus(ProjectStatus status);

    List<Team> findByIsOpenTrue();

    List<Team> findByLeaderId(Long leaderId);

    // Search open teams by name or tech stack
    @Query("SELECT t FROM Team t WHERE t.isOpen = true AND " +
           "(LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.techStack) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Team> searchOpenTeams(@Param("keyword") String keyword);
}

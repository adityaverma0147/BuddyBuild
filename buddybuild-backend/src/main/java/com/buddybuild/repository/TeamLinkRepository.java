package com.buddybuild.repository;

import com.buddybuild.entity.TeamLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamLinkRepository extends JpaRepository<TeamLink, Long> {
    List<TeamLink> findByTeamIdOrderByCreatedAtAsc(Long teamId);
}

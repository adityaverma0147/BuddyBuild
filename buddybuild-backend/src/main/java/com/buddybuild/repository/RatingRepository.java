package com.buddybuild.repository;

import com.buddybuild.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByRateeId(Long rateeId);

    List<Rating> findByRaterId(Long raterId);

    List<Rating> findByTeamId(Long teamId);

    boolean existsByRaterIdAndRateeIdAndTeamId(Long raterId, Long rateeId, Long teamId);

    // Average score for a user
    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.ratee.id = :userId")
    Double findAverageScoreByUserId(@Param("userId") Long userId);
}

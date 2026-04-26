package com.buddybuild.repository;

import com.buddybuild.entity.User;
import com.buddybuild.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Query(value = "SELECT * FROM users WHERE BINARY email = :email", nativeQuery = true)
    Optional<User> findByEmailCaseSensitive(@Param("email") String email);

    boolean existsByEmail(String email);

    Optional<User> findByResetToken(String token);

    List<User> findByRole(Role role);

    // Find users NOT in any team (team is null) — for discovery
    @Query("SELECT u FROM User u WHERE u.team IS NULL AND u.id != :currentUserId AND u.role = 'STUDENT'")
    List<User> findAvailableStudents(@Param("currentUserId") Long currentUserId);

    // Search users by name or skill
    @Query("SELECT DISTINCT u FROM User u JOIN u.skills ss JOIN ss.skill s " +
           "WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :skill, '%'))")
    List<User> findBySkillName(@Param("skill") String skill);
}

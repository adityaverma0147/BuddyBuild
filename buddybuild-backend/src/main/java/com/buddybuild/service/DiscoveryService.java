package com.buddybuild.service;

import com.buddybuild.dto.response.TeamResponse;
import com.buddybuild.dto.response.UserResponse;
import com.buddybuild.mapper.TeamMapper;
import com.buddybuild.mapper.UserMapper;
import com.buddybuild.repository.TeamRepository;
import com.buddybuild.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiscoveryService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final UserMapper userMapper;
    private final TeamMapper teamMapper;
    private final UserService userService;

    // ── Find students who are not in any team yet ─────────────────────────────
    public List<UserResponse> findAvailableStudents(String currentUserEmail) {
        Long currentUserId = userService.findByEmail(currentUserEmail).getId();
        return userRepository.findAvailableStudents(currentUserId).stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ── Find students by skill ────────────────────────────────────────────────
    public List<UserResponse> findStudentsBySkill(String skillName) {
        return userRepository.findBySkillName(skillName).stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ── Find all open teams ───────────────────────────────────────────────────
    public List<TeamResponse> findOpenTeams() {
        return teamRepository.findByIsOpenTrue().stream()
                .map(teamMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ── Search teams by keyword (name or tech stack) ──────────────────────────
    public List<TeamResponse> searchTeams(String keyword) {
        return teamRepository.searchOpenTeams(keyword).stream()
                .map(teamMapper::toResponse)
                .collect(Collectors.toList());
    }
}

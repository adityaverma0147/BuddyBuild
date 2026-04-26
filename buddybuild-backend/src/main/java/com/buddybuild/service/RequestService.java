package com.buddybuild.service;

import com.buddybuild.dto.request.JoinRequestDTO;
import com.buddybuild.dto.response.RequestResponse;
import com.buddybuild.entity.*;
import com.buddybuild.enums.RequestStatus;
import com.buddybuild.exception.CustomException;
import com.buddybuild.exception.ResourceNotFoundException;
import com.buddybuild.repository.RequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final RequestRepository requestRepository;
    private final UserService userService;
    private final TeamService teamService;

    // ── Student sends a join request ──────────────────────────────────────────
    @Transactional
    public RequestResponse sendRequest(String senderEmail, JoinRequestDTO dto) {
        User sender = userService.findByEmail(senderEmail);
        Team team   = teamService.findTeamById(dto.getTeamId());

        if (sender.getTeam() != null)
            throw new CustomException("You are already in a team.");

        if (!team.isOpen())
            throw new CustomException("This team is not accepting new members.");

        if (team.getMembers().size() >= team.getMaxMembers())
            throw new CustomException("Team is full.");

        if (requestRepository.existsBySenderIdAndTeamIdAndStatus(
                sender.getId(), team.getId(), RequestStatus.PENDING))
            throw new CustomException("You already have a pending request for this team.");

        Request request = requestRepository.save(Request.builder()
                .sender(sender)
                .team(team)
                .message(dto.getMessage())
                .status(RequestStatus.PENDING)
                .build());

        return toResponse(request);
    }

    // ── Leader accepts or rejects a request ───────────────────────────────────
    @Transactional
    public RequestResponse handleRequest(String leaderEmail, Long requestId, boolean accept) {
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + requestId));

        Team team = request.getTeam();

        if (!team.getLeader().getEmail().equals(leaderEmail))
            throw new CustomException("Only the team leader can handle join requests.");

        if (request.getStatus() != RequestStatus.PENDING)
            throw new CustomException("Request has already been processed.");

        if (accept) {
            if (team.getMembers().size() >= team.getMaxMembers())
                throw new CustomException("Team is already full.");

            User applicant = request.getSender();
            applicant.setTeam(team);
            team.getMembers().add(applicant);

            // Auto-close team when it reaches capacity
            if (team.getMembers().size() >= team.getMaxMembers())
                team.setOpen(false);

            request.setStatus(RequestStatus.ACCEPTED);
        } else {
            request.setStatus(RequestStatus.REJECTED);
        }

        return toResponse(requestRepository.save(request));
    }

    // ── Leader views all pending requests for their team ──────────────────────
    public List<RequestResponse> getPendingRequestsForTeam(String leaderEmail, Long teamId) {
        Team team = teamService.findTeamById(teamId);
        if (!team.getLeader().getEmail().equals(leaderEmail))
            throw new CustomException("Only the team leader can view requests.");

        return requestRepository.findByTeamIdAndStatus(teamId, RequestStatus.PENDING).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Student views their own sent requests ─────────────────────────────────
    public List<RequestResponse> getMyRequests(String email) {
        User user = userService.findByEmail(email);
        return requestRepository.findBySenderId(user.getId()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelRequest(String email, Long requestId) {
        User user = userService.findByEmail(email);
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + requestId));

        if (!request.getSender().getId().equals(user.getId())) {
            throw new CustomException("You can only cancel your own requests.");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new CustomException("Only pending requests can be cancelled.");
        }

        requestRepository.delete(request);
    }

    // ── Internal mapper ───────────────────────────────────────────────────────
    private RequestResponse toResponse(Request r) {
        return RequestResponse.builder()
                .id(r.getId())
                .senderId(r.getSender().getId())
                .senderName(r.getSender().getFullName())
                .senderEmail(r.getSender().getEmail())
                .teamId(r.getTeam().getId())
                .teamName(r.getTeam().getName())
                .message(r.getMessage())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .build();
    }
}

package com.buddybuild.repository;

import com.buddybuild.entity.Request;
import com.buddybuild.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    List<Request> findByTeamId(Long teamId);

    List<Request> findBySenderId(Long senderId);

    List<Request> findByTeamIdAndStatus(Long teamId, RequestStatus status);

    Optional<Request> findBySenderIdAndTeamId(Long senderId, Long teamId);

    boolean existsBySenderIdAndTeamIdAndStatus(Long senderId, Long teamId, RequestStatus status);
}

package com.buddybuild.dto.response;

import com.buddybuild.enums.RequestStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RequestResponse {
    private Long id;
    private Long senderId;
    private String senderName;
    private String senderEmail;
    private Long teamId;
    private String teamName;
    private String message;
    private RequestStatus status;
    private LocalDateTime createdAt;
}

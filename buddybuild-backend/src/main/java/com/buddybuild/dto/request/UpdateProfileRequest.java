package com.buddybuild.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String fullName;
    private String bio;
    private String profilePicture;
    private String semester;
    private String section;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;
}

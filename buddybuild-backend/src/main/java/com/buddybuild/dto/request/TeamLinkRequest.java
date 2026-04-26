package com.buddybuild.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamLinkRequest {

    @NotBlank(message = "Link label is required")
    private String label;

    @NotBlank(message = "Link URL is required")
    private String url;

    private String type;
}

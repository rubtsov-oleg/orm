package com.skillfactory.platform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddTagRequest {

    @NotBlank(message = "Tag name is required")
    private String tagName;
}

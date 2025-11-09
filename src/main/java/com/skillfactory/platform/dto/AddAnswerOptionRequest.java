package com.skillfactory.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddAnswerOptionRequest {

    @NotBlank(message = "Answer text is required")
    private String text;

    @NotNull(message = "Is correct flag is required")
    private Boolean isCorrect;
}

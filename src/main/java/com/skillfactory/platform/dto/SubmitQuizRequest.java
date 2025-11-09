package com.skillfactory.platform.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class SubmitQuizRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotEmpty(message = "Answers are required")
    private Map<Long, Long> answers;
}

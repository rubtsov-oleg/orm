package com.skillfactory.platform.dto;

import com.skillfactory.platform.entity.Enrollment;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateEnrollmentStatusRequest {

    @NotNull(message = "Status is required")
    private Enrollment.EnrollmentStatus status;
}

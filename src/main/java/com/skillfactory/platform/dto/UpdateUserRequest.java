package com.skillfactory.platform.dto;

import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {
    private String name;

    @Email(message = "Email should be valid")
    private String email;
}

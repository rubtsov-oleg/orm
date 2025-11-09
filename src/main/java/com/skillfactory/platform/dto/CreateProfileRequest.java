package com.skillfactory.platform.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProfileRequest {
    private String bio;
    private String avatarUrl;
    private String phoneNumber;
}

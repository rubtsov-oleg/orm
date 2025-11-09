package com.skillfactory.platform.controller;

import com.skillfactory.platform.dto.CreateProfileRequest;
import com.skillfactory.platform.dto.CreateUserRequest;
import com.skillfactory.platform.entity.Profile;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "API для управления пользователями и профилями")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Создать нового пользователя",
            description = "Создает нового пользователя (студента, преподавателя или администратора)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан",
                    content = @Content(schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или email уже используется")
    })
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        logger.info("POST /api/users - Creating user: email={}, role={}", request.getEmail(), request.getRole());
        User user = userService.createUser(request.getName(), request.getEmail(), request.getRole());
        logger.info("User created successfully via API: userId={}", user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @Operation(
            summary = "Создать профиль пользователя",
            description = "Создает профиль для пользователя с дополнительной информацией"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Профиль успешно создан",
                    content = @Content(schema = @Schema(implementation = Profile.class))),
            @ApiResponse(responseCode = "400", description = "Некорректные данные или профиль уже существует"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    @PostMapping("/{id}/profile")
    public ResponseEntity<Profile> createProfile(
            @Parameter(description = "ID пользователя", required = true) @PathVariable Long id,
            @Valid @RequestBody CreateProfileRequest request) {
        logger.info("POST /api/users/{}/profile - Creating profile: bio={}", id, request.getBio());
        Profile profile = userService.createProfile(id, request.getBio(), request.getAvatarUrl(), request.getPhoneNumber());
        logger.info("Profile created successfully via API: profileId={}, userId={}", profile.getId(), id);
        return ResponseEntity.status(HttpStatus.CREATED).body(profile);
    }
}

package com.skillfactory.platform.service;

import com.skillfactory.platform.entity.Profile;
import com.skillfactory.platform.entity.User;
import com.skillfactory.platform.exception.ResourceNotFoundException;
import com.skillfactory.platform.repository.ProfileRepository;
import com.skillfactory.platform.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;

    @Autowired
    public UserService(UserRepository userRepository, ProfileRepository profileRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public User createUser(String name, String email, User.UserRole role) {
        logger.debug("Creating user: name={}, email={}, role={}", name, email, role);

        if (userRepository.findByEmail(email).isPresent()) {
            logger.warn("User with email {} already exists", email);
            throw new RuntimeException("User with this email already exists");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);

        User savedUser = userRepository.save(user);
        logger.info("User created: userId={}, email={}, role={}", savedUser.getId(), email, role);
        return savedUser;
    }

    @Transactional
    public Profile createProfile(Long userId, String bio, String avatarUrl, String phoneNumber) {
        logger.debug("Creating profile for user: userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found with id: {}", userId);
                    return new ResourceNotFoundException("User not found");
                });

        if (user.getProfile() != null) {
            logger.warn("User {} already has a profile", userId);
            throw new RuntimeException("User already has a profile");
        }

        Profile profile = new Profile();
        profile.setUser(user);
        profile.setBio(bio);
        profile.setAvatarUrl(avatarUrl);
        profile.setPhoneNumber(phoneNumber);

        profile = profileRepository.save(profile);
        user.setProfile(profile);
        userRepository.save(user);

        logger.info("Profile created for user: userId={}, profileId={}", userId, profile.getId());
        return profile;
    }

    public User getUserById(Long userId) {
        logger.debug("Getting user by id: {}", userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found with id: {}", userId);
                    return new ResourceNotFoundException("User not found");
                });
    }

    public List<User> getAllUsers() {
        logger.debug("Getting all users");
        List<User> users = userRepository.findAll();
        logger.debug("Found {} users", users.size());
        return users;
    }

    public List<User> getUsersByRole(User.UserRole role) {
        logger.debug("Getting users by role: {}", role);
        List<User> users = userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .toList();
        logger.debug("Found {} users with role {}", users.size(), role);
        return users;
    }

    @Transactional
    public User updateUser(Long userId, String name, String email) {
        logger.debug("Updating user: userId={}, name={}, email={}", userId, name, email);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.error("User not found with id: {}", userId);
                    return new ResourceNotFoundException("User not found");
                });

        if (name != null) {
            user.setName(name);
        }
        if (email != null) {
            if (userRepository.findByEmail(email).isPresent() && !user.getEmail().equals(email)) {
                logger.warn("Email {} already in use", email);
                throw new RuntimeException("Email already in use");
            }
            user.setEmail(email);
        }

        User updatedUser = userRepository.save(user);
        logger.info("User updated: userId={}, newEmail={}", userId, email);
        return updatedUser;
    }
}

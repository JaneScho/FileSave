package de.hsos.swa.filesave.security.entity;

import java.util.Optional;

import jakarta.validation.Valid;

public interface UserRepoInterface {
    Optional<UserEntity> createUser(@Valid UserEntity userEntity);
    Optional<UserEntity> getUser(String username);
}

package de.hsos.swa.filesave.security.entity;

import java.util.Optional;

import de.hsos.swa.filesave.gateway.database.UserJPAEntity;
import jakarta.validation.Valid;

/**
 * @author Chantal Westenberg
 */
public interface UserRepoInterface {
    Optional<UserEntity> createUser(@Valid UserEntity userEntity);
    Optional<UserEntity> getUser(String username);
    Optional<UserJPAEntity> getUserJPA(String username);
}

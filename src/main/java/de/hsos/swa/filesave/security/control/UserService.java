package de.hsos.swa.filesave.security.control;

import java.util.Optional;

import de.hsos.swa.filesave.gateway.database.UserJPAEntity;
import de.hsos.swa.filesave.security.entity.UserEntity;
import de.hsos.swa.filesave.security.entity.UserRepoInterface;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

/**
 * @author Chantal Westenberg
 */
@ApplicationScoped
public class UserService {

    private UserRepoInterface userRepoInterface;

    @Inject
    public UserService(UserRepoInterface userRepoInterface){
        this.userRepoInterface = userRepoInterface;
    }

    @Transactional
    public Optional<UserEntity> createUser(@Valid UserEntity userEntity){
        return this.createUser(userEntity);
    }

    public Optional<UserEntity> getUser(String username){
        return this.userRepoInterface.getUser(username);
    }

    public Optional<UserJPAEntity> getUserJPA(String username){
        return this.getUserJPA(username);
    }
}

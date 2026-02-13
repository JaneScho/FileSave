package de.hsos.swa.filesave.gateway.database;

import java.util.Optional;

import de.hsos.swa.filesave.security.entity.UserEntity;
import de.hsos.swa.filesave.security.entity.UserRepoInterface;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;

/**
 * This repository is used for operations on the database concerning the {@Link UserJPAEntity}
 * 
 * @author Chantal Westenberg
 */
@ApplicationScoped
public class UserRepository implements UserRepoInterface{

    private EntityManager em;

    @Inject
    public UserRepository(EntityManager em){
        this.em = em;
    }

    @Override
    public Optional<UserEntity> createUser(@Valid UserEntity userEntity){
        UserJPAEntity exists = em.find(UserJPAEntity.class, userEntity.getUsername());

        if(exists == null){
            UserJPAEntity newUser = new UserJPAEntity(userEntity.getUsername());
            em.persist(newUser);
            return Optional.ofNullable(UserEntity.Converter.toUserEntity(newUser));
        } else {
            return Optional.ofNullable(UserEntity.Converter.toUserEntity(exists));
        }
    }

    @Override
    public Optional<UserEntity> getUser(String username){
        UserJPAEntity user = em.find(UserJPAEntity.class, username);
        if(user == null){
            return Optional.empty();
        } else {
            return Optional.ofNullable(UserEntity.Converter.toUserEntity(user));
        }   
    }

    @Override
    public Optional<UserJPAEntity> getUserJPA(String username){
        UserJPAEntity user = em.find(UserJPAEntity.class, username);
        return Optional.ofNullable(user);
  
    }

}

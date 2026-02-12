package de.hsos.swa.filesave.security.entity;

import java.io.Serializable;
import java.util.Objects;

import de.hsos.swa.filesave.gateway.database.UserJPAEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidUserConstraint;

/**
 * @author Chantal Westenberg
 */
@ValidUserConstraint
public class UserEntity implements Serializable{

    private String username;

    public UserEntity(String username){
        this.username = username;
    }

    public String getUsername(){
        return this.username;
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.username);
    }

    @Override
    public boolean equals(Object obj){
        if(obj == this){
            return true;
        }

        if(obj instanceof UserEntity){
            UserEntity other = (UserEntity) obj;
            return this.getUsername().equals(other.getUsername());
        }

        return false;
    }


    public static class Converter {

        public static UserEntity toUserEntity(UserJPAEntity jpaEntity){
            return new UserEntity(jpaEntity.getUsername());
        }
        
    }


}

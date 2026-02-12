package de.hsos.swa.filesave.gateway.database;

import java.io.Serializable;
import java.util.Objects;

import de.hsos.swa.filesave.shared.validation.constraints.ValidUserConstraint;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * @author Chantal Westenberg
 */
@Entity(name = "App_User")
@ValidUserConstraint
public class UserJPAEntity implements Serializable{

    private String username;

    public UserJPAEntity(){};

    public UserJPAEntity(String username){
        this.username = username;
    }

    @Id
    public String getUsername(){
        return this.username;
    }

    @Override
    public int hashCode(){
        return Objects.hash(this.username);
    }

    @Override
    public boolean equals(Object obj){
        if(this == obj){
            return true;
        }

        if(obj instanceof UserJPAEntity){
            UserJPAEntity other = (UserJPAEntity) obj;
            return this.getUsername().equals(other.getUsername());
        }

        return false;
    }

}

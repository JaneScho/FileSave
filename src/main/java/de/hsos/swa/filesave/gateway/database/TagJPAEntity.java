package de.hsos.swa.filesave.gateway.database;

import java.io.Serializable;
import java.util.Objects;

import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * @author Chantal Westenberg
 */
@Entity(name="Tag")
@ValidTagInputConstraint
public class TagJPAEntity implements Serializable{
    private String tagInhalt;

    @Id
    public String getTagInhalt(){
        return this.tagInhalt;
    }

    public void setTagInhalt(String tagInhalt){
        this.tagInhalt = tagInhalt;
    }

    @Override
    public int hashCode(){
        return Objects.hash(tagInhalt);
    }

    @Override
    public boolean equals(Object obj){
        if(obj == this){
            return true;
        }

        if(obj instanceof TagJPAEntity){
            TagJPAEntity other = (TagJPAEntity) obj;
            return this.tagInhalt.equals(other.tagInhalt);
        }

        return false;
    }


}

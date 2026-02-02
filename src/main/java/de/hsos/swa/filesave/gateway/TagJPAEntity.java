package de.hsos.swa.filesave.gateway;

import java.io.Serializable;

import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

/**
 * @author Chantal Westenberg
 */
//TODO: might get relocated to gateway
@Entity(name="Tag")
@ValidTagInputConstraint
public class TagJPAEntity implements Serializable{
    private long id;
    private String tagInhalt;

    @Id
    @GeneratedValue
    public long getId(){
        return id;
    }

    public void setId(long id){
        this.id = id;
    }

    public String getTagInhalt(){
        return this.tagInhalt;
    }

    public void setTagInhalt(String tagInhalt){
        this.tagInhalt = tagInhalt;
    }

    @Override
    public int hashCode(){
        return (int)id;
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

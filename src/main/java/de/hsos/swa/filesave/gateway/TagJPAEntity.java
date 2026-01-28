package de.hsos.swa.filesave.gateway;

import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

/**
 * @author Chantal Westenberg
 */
@Entity(name="Tag")
public class TagJPAEntity implements Serializable{
    private Long id;
    private String tagInhalt;

    @Id
    @GeneratedValue
    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public String getTagInhalt(){
        return this.tagInhalt;
    }

    public void setTagInhalt(String tagInhalt){
        this.tagInhalt = tagInhalt;
    }

}

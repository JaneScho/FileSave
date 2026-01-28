package de.hsos.swa.filesave.gateway;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity(name="FileData")
public class FileDataJPAEntity {

    //TODO: owner
    private Long id;
    private boolean shared;
    private String filepath;
    private String filename;

    @Id
    @GeneratedValue
    public Long getId(){
        return id;
    }
    public void setId(Long id){
        this.id = id;
    }

    public boolean isShared(){
        return shared;
    }

    public void setShared(boolean shared){
        this.shared = shared;
    }

    public String getFilename(){
        return this.filename;
    }


}

package de.hsos.swa.filesave.gateway;

import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.shared.Filetype;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;

@Entity(name="FileData")
public class FileDataJPAEntity {

    //TODO: Valid

    @EmbeddedId
    private FileId fileId;
    private boolean shared;
    @Enumerated(EnumType.STRING)
    private Filetype filetype;
    @ManyToMany(fetch = FetchType.EAGER)
    private List<TagJPAEntity> tags;
    //TODO: owner

    public FileDataJPAEntity(){
        this.tags = new ArrayList<>();
        //TODO: add default code
    }
    public FileDataJPAEntity(String filename, String filepath,
    boolean shared, Filetype filetype){
        this.fileId = new FileId(filename, filepath);
        this.shared = shared;
        this.filetype = filetype;
        this.tags = new ArrayList<>();
    }
    
    public boolean isShared(){
        return shared;
    }
    public void setShared(boolean shared){
        this.shared = shared;
    }

    public String getFilename(){
        return this.fileId.getFilename();
    }

    public String getFilepath(){
        return this.fileId.getFilepath();
    }

    public Filetype getFiletype(){
        return this.filetype;
    }

    public List<TagJPAEntity> getTags(){
        return this.tags;
    }
    public void setTags(List<TagJPAEntity> tags){
        this.tags = tags;
    }

    @Override
    public int hashCode(){
        return this.fileId.hashCode();
    }

    @Override
    public boolean equals(Object obj){
        if(obj == this){
            return true;
        }

        if(obj instanceof FileDataJPAEntity){
            FileDataJPAEntity other = (FileDataJPAEntity) obj;
            return this.getFilename().equals(other.getFilename()) &&
            this.getFilepath().equals(other.getFilepath());
        }

        return false;
    }

}

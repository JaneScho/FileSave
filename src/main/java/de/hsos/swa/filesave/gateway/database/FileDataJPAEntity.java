package de.hsos.swa.filesave.gateway.database;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.shared.Filetype;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.validation.Valid;

@Entity(name="FileData")
@ValidFileDataConstraint
public class FileDataJPAEntity implements Serializable{

    @EmbeddedId
    private FileId fileId;
    private boolean shared;
    @Enumerated(EnumType.STRING)
    private Filetype filetype;
    @ManyToMany(fetch = FetchType.EAGER)
    @Valid
    private List<TagJPAEntity> tags;
    
    @ManyToOne
    private UserJPAEntity owner;

    private boolean inGallery;

    public FileDataJPAEntity(){
        this.tags = new ArrayList<>();
    }
    public FileDataJPAEntity(String filename, 
                            String filepath,
                            boolean shared, 
                            Filetype filetype, 
                            UserJPAEntity owner,
                            boolean inGallery){
        this.fileId = new FileId(filename, filepath);
        this.shared = shared;
        this.filetype = filetype;
        this.tags = new ArrayList<>();
        this.owner = owner;
        this.inGallery = inGallery;
    }

    public UserJPAEntity getOwner(){
        return this.owner;
    }

    public boolean isInGallery(){
        return this.inGallery;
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

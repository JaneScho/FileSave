package de.hsos.swa.filesave.bearbeiten.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.hsos.swa.filesave.gateway.database.FileDataJPAEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.Valid;
/**
 * This class defines the fileData representation within the entity layer.
 * @author Chantal Westenberg
 */
@ValidFileDataConstraint
public class FileDataEntity implements Serializable{

    private String filename;
    private String filepath;
    private boolean shared;
    private String filetype;
    
    private List<@Valid TagEntity> tags;
    
    private String owner;

    public FileDataEntity(){
        this.tags = new ArrayList<>();
    }

    public String getOwner(){
        return this.owner;
    }

    public void setOwner(String owner){
        this.owner = owner;
    }

    public String getFilename(){
        return this.filename;
    }
    public void setFilename(String filename){
        this.filename = filename;
    }

    public String getFilepath(){
        return this.filepath;
    }
    public void setFilepath(String filepath){
        this.filepath = filepath;
    }

    public boolean isShared(){
        return this.shared;
    }
    public void setShared(boolean shared){
        this.shared = shared;
    }

    public String getFiletype(){
        return this.filetype;
    }
    public void setFiletype(String filetype){
        this.filetype = filetype;
    }

    public List<TagEntity> getTags(){
        return this.tags;
    }
    public void setTags(List<TagEntity> tags){
        this.tags = tags;
    }

    @Override
    public int hashCode(){
        return Objects.hash(filename, filepath);
    }

    @Override
    public boolean equals(Object obj){
        if(obj == this){
            return true;
        }

        if(obj instanceof FileDataEntity){
            FileDataEntity other = (FileDataEntity) obj;
            return this.getFilename().equals(other.getFilename()) &&
            this.getFilepath().equals(other.getFilepath());
        }

        return false;
    }

    public static class  Converter {
    
        public static FileDataEntity toFileData(FileDataJPAEntity jpaEntity){
            FileDataEntity fileData = new FileDataEntity();
            fileData.setFilename(jpaEntity.getFilename());
            fileData.setFilepath(jpaEntity.getFilepath());
            fileData.setShared(jpaEntity.isShared());
            fileData.setFiletype(jpaEntity.getFiletype());
            fileData.setOwner(jpaEntity.getOwner().getUsername());

            List<TagEntity> tags = jpaEntity.getTags().stream()
            .map(TagEntity::toEntity).toList();
            fileData.setTags(tags);

            return fileData;
        }
        
    }

}

package de.hsos.swa.filesave.bearbeiten.entity;

import java.io.Serializable;
import java.util.Collection;

public class FileDataEntity implements Serializable{

    private Long fileId;
    private String filename;
    private String filepath;
    private Long fileOwner;
    private Collection<TagEntity> tags;


    public Long getFileId(){
        return this.fileId;
    }
    public String getFilename(){
        return this.filename;
    }

    public String getFilepath(){
        return this.filepath;
    }

    public Long getFileOwner(){
        return this.fileOwner;
    }

    public Collection<TagEntity> getTags(){
        return this.tags;
    }

}

package de.hsos.swa.filesave.gateway.database;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Embeddable;

/**
 * This class is used as a combined key for the {@Link FileDataJPAEntity}
 * 
 * @author Chantal Westenberg
 */
@Embeddable
public class FileId implements Serializable{
    private String filename;
    private String filepath;

    public FileId(String filename, String filepath){
        this.filename = filename;
        this.filepath = filepath;
    }

    public FileId(){
        
    }

    public String getFilename(){
        return this.filename;
    }
    public String getFilepath(){
        return this.filepath;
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

        if(obj instanceof FileId){
            FileId other = (FileId) obj;
            return this.filename.equals(other.filename) &&
            this.filepath.equals(other.filepath);
        }

        return false;
    }

}

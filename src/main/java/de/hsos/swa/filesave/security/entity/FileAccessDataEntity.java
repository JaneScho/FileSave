package de.hsos.swa.filesave.security.entity;

import java.io.Serializable;

import de.hsos.swa.filesave.gateway.database.FileDataJPAEntity;

/**
 * This class represents the data needed to check a users authorisation.
 * 
 * @author Chantal Westenberg
 */
public class FileAccessDataEntity implements Serializable{

    private int hashCode;
    private String owner;
    private boolean shared;

    public FileAccessDataEntity(int hashCode,
    String owner,
    boolean shared){
        this.hashCode = hashCode;
        this.owner = owner;
        this.shared = shared;
    }

    public String getOwner(){
        return this.owner;
    }

    public boolean getShared(){
        return this.shared;
    }

    @Override
    public int hashCode(){
       return this.hashCode;
    }

    @Override
    public boolean equals(Object obj){
        if(obj == this){
            return true;
        }

        if(obj instanceof FileAccessDataEntity){
            FileAccessDataEntity other = (FileAccessDataEntity) obj;
            return this.getOwner().equals(other.getOwner())
                    && this.getShared() == other.getShared()
                    && this.hashCode() == other.hashCode();
        }

        return false;
    }

    public static class  Converter {
    
        public static FileAccessDataEntity toFileAccessData(FileDataJPAEntity jpaEntity){
            return new FileAccessDataEntity(jpaEntity.hashCode(), jpaEntity.getOwner().getUsername(), jpaEntity.isShared());
        }
        
    }


}

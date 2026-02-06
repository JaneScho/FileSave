package de.hsos.swa.filesave.download.boundary.rest.dto;

import de.hsos.swa.filesave.download.entity.FileListEntity;

public record FileListDTO(String filename, String filepath,
    boolean isFolder) {
    
    public static FileListDTO toDTO(FileListEntity entity){
        return new FileListDTO(entity.getFileName(), 
        entity.getFilePath(), 
        entity.isFolder());
    }
}

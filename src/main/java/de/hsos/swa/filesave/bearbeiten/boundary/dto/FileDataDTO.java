package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;

public record FileDataDTO(Long fileId, String filename, String filepath,
Long fileOwner, List<TagDTO> tags) {

    public static FileDataDTO toDTO(FileDataEntity entity){
        return new FileDataDTO(entity.getFileId(), 
        entity.getFilename(), 
        entity.getFilepath(), 
        entity.getFileOwner(),
        entity.getTags().stream().map(TagDTO::toDTO).toList());
    }
}

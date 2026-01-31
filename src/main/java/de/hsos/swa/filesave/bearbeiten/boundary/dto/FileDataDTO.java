package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;

/**
 * @author Chantal Westenberg
 */
public record FileDataDTO(String filename, String filepath, List<TagDTO> tags) {

    public static FileDataDTO toDTO(FileDataEntity entity){
        return new FileDataDTO( 
            entity.getFilename(), 
        entity.getFilepath(), 
        entity.getTags().stream().map(TagDTO::toDTO).toList());
    }

    public static List<TagEntity> toEntityList(FileDataDTO dto){
        return dto.tags.stream().map(TagDTO::toEntity).toList();
    }
}

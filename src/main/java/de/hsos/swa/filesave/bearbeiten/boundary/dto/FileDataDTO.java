package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.ArrayList;
import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.Filetype;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.Valid;
import jakarta.ws.rs.core.UriInfo;

/**
 * @author Chantal Westenberg
 */
@ValidFileDataConstraint
public record FileDataDTO(String filename, 
String filepath, 
boolean shared,
Filetype filetype,
@Valid List<TagDTO> tags,
List<LinkDTO> links) {

    public static FileDataDTO toDTO(FileDataEntity entity, UriInfo uriInfo){
        List<LinkDTO> links = new ArrayList<>();

        //TODO: download link
        //TODO: edit tags link
        //TODO: delete link
        
        return new FileDataDTO( 
            entity.getFilename(), 
        entity.getFilepath(), 
        entity.isShared(),
        entity.getFiletype(),
        entity.getTags().stream().map(tag -> TagDTO.toDTO(tag, List.of())).toList(),
        links);
    }

    public static List<TagEntity> toEntityList(FileDataDTO dto){
        return dto.tags.stream().map(TagDTO::toEntity).toList();
    }
}

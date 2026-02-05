package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.Valid;

/**
 * @author Chantal Westenberg
 */
@Schema(name = "FileDataReducedForEditDTO",
description = "The reduced representation of file data used as an input to change the tag list associated with a file.")
@ValidFileDataConstraint
public record FileDataReducedForEditDTO(String filename, 
String filepath, 
@Schema(description = "the full list of Tags to associate with the file") @Valid List<TagDTO> tags) {

    public static FileDataReducedForEditDTO toDTO(FileDataEntity entity){

        return new FileDataReducedForEditDTO( 
            entity.getFilename(), 
        entity.getFilepath(), 
        entity.getTags().stream().map(tag -> TagDTO.toDTO(tag, List.of())).toList());
    }

    public static List<TagEntity> toEntityList(FileDataReducedForEditDTO dto){
        /*
        if(dto.tags().isEmpty()){
            return new ArrayList<>();
        }

         */
        return dto.tags.stream().map(TagDTO::toEntity).toList();
    }
}

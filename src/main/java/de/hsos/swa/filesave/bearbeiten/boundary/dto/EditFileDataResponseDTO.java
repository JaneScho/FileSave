package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.Valid;
import jakarta.ws.rs.core.UriInfo;

/**
 * @author Chantal Westenberg
 */
@Schema(name = "FileDataReducedForEditDTO",
description = "The reduced representation of file data used as an input to change the tag list associated with a file.")
@ValidFileDataConstraint
public record EditFileDataResponseDTO(String filename, 
String filepath, 
@Schema(description = "the full list of Tags to associate with the file") @Valid List<TagDTO> tags,
List<LinkDTO> links) {

    public static EditFileDataResponseDTO toDTO(FileDataEntity entity, UriInfo uriInfo){

        List<LinkDTO> links;

        //TODO: level 3

        /*
        if(entity.isInGallery()){
            links = LinkDTO.imageLinks(uriInfo, entity.getFilename(), entity.getFilepath());
        } else {
          */
            links = LinkDTO.fileLinks(uriInfo, entity.getFilename(), entity.getFilepath());

        return new EditFileDataResponseDTO( 
            entity.getFilename(), 
        entity.getFilepath(), 
        entity.getTags().stream().map(tag -> TagDTO.toDTO(tag, List.of())).toList(),
        links);
    }

    public static List<TagEntity> toEntityList(EditFileDataResponseDTO dto){
        /*
        if(dto.tags().isEmpty()){
            return new ArrayList<>();
        }

         */
        return dto.tags.stream().map(TagDTO::toEntity).toList();
    }
}

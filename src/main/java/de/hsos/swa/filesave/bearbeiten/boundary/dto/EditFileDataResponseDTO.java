package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.Valid;

/**
 * This record is used as a reduced representation of file data used in responses to edit requests on the file data
 * @author Chantal Westenberg
 */
@Schema(name = "EditFileDataResponseDTO",
        description = "A reduced representation of file data used in responses to edit requests on the file data.")
@ValidFileDataConstraint
public record EditFileDataResponseDTO(  String filename,
                                        String filepath, 
                                        @Schema(description = "the full list of Tags to associate with the file") 
                                            List<@Valid TagDTO> tags,
                                        List<LinkDTO> links) {

    public static EditFileDataResponseDTO toDTO(FileDataEntity entity, List<LinkDTO> links){

        return new EditFileDataResponseDTO(
            entity.getFilename(), 
            entity.getFilepath(), 
            entity.getTags().stream().map(tag -> TagDTO.toDTO(tag, List.of())).toList(),
            links);
    }
}

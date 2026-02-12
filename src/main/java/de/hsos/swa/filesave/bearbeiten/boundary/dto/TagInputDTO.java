package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
/**
 * This record defines the json displaying the content of a Tag used in requests
 * @author Chantal Westenberg
 */
@Schema(name = "TagInputDTO",
        description = "The json displaying the content of a Tag used in requests.")
@ValidTagInputConstraint
public record TagInputDTO(String tagContent) {

    public static TagEntity toEntity(TagInputDTO dto){
        return new TagEntity(dto.tagContent());
    }
}

package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
/**
 * @author Chantal Westenberg
 */
@Schema(name = "TagInputDTO",
description = "The json displaying the content of a Tag to create.")
@ValidTagInputConstraint
public record TagInputDTO(String tagContent) {

    public static TagEntity toEntity(TagInputDTO dto){
        return new TagEntity(dto.tagContent());
    }
}

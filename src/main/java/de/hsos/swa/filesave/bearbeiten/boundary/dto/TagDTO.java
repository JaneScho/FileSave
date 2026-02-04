package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;

@ValidTagInputConstraint
public record TagDTO(Long id, 
String tag,
List<LinkDTO> links) {

    public static TagDTO toDTO(TagEntity entity, List<LinkDTO> links){
        return new TagDTO(entity.getId(), entity.getTagInhalt(), links);
    }

    public static TagEntity toEntity(TagDTO dto){
        return new TagEntity(dto.id(), dto.tag());
    }
    
}

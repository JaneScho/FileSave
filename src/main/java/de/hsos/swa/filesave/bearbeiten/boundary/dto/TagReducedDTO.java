package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;

public record TagReducedDTO(Long id, 
String tag) {
    public static TagReducedDTO toDTO(TagEntity entity){
        return new TagReducedDTO(entity.getId(), entity.getTagInhalt());
    }

    public static TagEntity toEntity(TagReducedDTO dto){
        return new TagEntity(dto.id(), dto.tag());
    }
}

package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;

public record TagDTO(Long id, String tag) {

    public static TagDTO toDTO(TagEntity entity){
        return new TagDTO(entity.getId(), entity.getTagInhalt());
    }

    public static TagEntity toEntity(TagDTO dto){
        return new TagEntity(dto.id, dto.tag);
    }

}

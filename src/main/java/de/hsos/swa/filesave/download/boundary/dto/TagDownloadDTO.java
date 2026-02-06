package de.hsos.swa.filesave.download.boundary.rest.dto;

import de.hsos.swa.filesave.download.entity.Tag;

public record TagDownloadDTO(String tagName) {
    public static TagDownloadDTO toDTO(Tag entity){
        return new TagDownloadDTO(entity.getTagName());
    }
}

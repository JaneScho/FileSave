package de.hsos.swa.filesave.download.boundary.dto;

import de.hsos.swa.filesave.download.entity.Tag;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;

/**
 * @author Jannes Schophuis
 */
@ValidTagInputConstraint
public record TagDownloadDTO(String tagName) {
    public static TagDownloadDTO toDTO(Tag entity){
        return new TagDownloadDTO(entity.getTagName());
    }
}

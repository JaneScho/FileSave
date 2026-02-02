package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.Collection;
import java.util.List;

public record TagCollectionDTO(
    Collection<TagDTO> items,
    List<LinkDTO> links
) {

}

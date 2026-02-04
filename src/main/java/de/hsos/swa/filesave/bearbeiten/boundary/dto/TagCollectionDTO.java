package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import de.hsos.swa.filesave.shared.hateoas.LinkDTO;

import java.util.Collection;
import java.util.List;

public record TagCollectionDTO(
    Collection<TagDTO> items,
    List<LinkDTO> links
) {

}

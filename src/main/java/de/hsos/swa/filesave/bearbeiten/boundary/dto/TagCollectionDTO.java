package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.shared.hateoas.LinkDTO;
import jakarta.validation.Valid;
/**
 * This method defines a collection to represent a list of Tags
 * 
 * @author Chantal Westenberg
 */
@Schema(name = "TagCollectionDTO",
        description = "A collection to represent a list of Tags")
public record TagCollectionDTO(
    @Schema(description = "The list of Tags") List<@Valid TagDTO> items,
    @Schema(description = "The hateos to navigate the api/tags endpoint") List<LinkDTO> links
) {

}

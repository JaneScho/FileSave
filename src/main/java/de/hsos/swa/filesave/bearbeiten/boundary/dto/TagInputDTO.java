package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;

@ValidTagInputConstraint
public record TagInputDTO(String tagContent) {

}

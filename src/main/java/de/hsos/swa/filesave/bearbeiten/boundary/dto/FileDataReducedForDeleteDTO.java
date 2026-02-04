package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;

@ValidFileDataConstraint
public record FileDataReducedForDeleteDTO(String filename, String filepath) {

}

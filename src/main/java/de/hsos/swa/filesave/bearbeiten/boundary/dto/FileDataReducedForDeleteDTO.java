package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;

@Schema(name = "FileDataReducedForDeleteDTO",
description = "The reduced representation of File data used as an input to identify the file to delete")
@ValidFileDataConstraint
public record FileDataReducedForDeleteDTO(String filename, String filepath) {

}

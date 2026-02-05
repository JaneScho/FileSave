package de.hsos.swa.filesave.bearbeiten.boundary.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.constraints.NotNull;

@Schema(name = "FileDataReducedForDeleteDTO",
description = "The reduced representation of File data used as an input to identify the file to delete")
@ValidFileDataConstraint
public record FileDataReducedForDeleteDTO(
    @NotNull(message = "Filename cannot be null")
    String filename, 
    @NotNull(message = "Filepath cannot be null")
    String filepath) {

}

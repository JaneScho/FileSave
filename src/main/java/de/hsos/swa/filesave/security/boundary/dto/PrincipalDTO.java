package de.hsos.swa.filesave.security.boundary.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * @author Chantal Westenberg
 */
@Schema(name = "PrincipalDTO",
description = "This DTO is used to store the needed user information received from the securityIdentity.")
public record PrincipalDTO(String username) {

}

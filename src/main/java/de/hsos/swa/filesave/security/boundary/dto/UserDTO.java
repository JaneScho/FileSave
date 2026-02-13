package de.hsos.swa.filesave.security.boundary.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import de.hsos.swa.filesave.security.entity.UserEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidUserConstraint;

/**
 * @author Chantal Westenberg
 */
@Schema(name = "UserDTO",
description = "This DTO is used to create new Users.")
@ValidUserConstraint
public record UserDTO(String username) {

    public static UserEntity toEntity(UserDTO userDTO){
        return new UserEntity(userDTO.username());
    }

    public static UserDTO toDTO(UserEntity entity){
        return new UserDTO(entity.getUsername());
    }

}

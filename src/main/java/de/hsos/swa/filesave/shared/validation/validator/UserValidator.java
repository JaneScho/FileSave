package de.hsos.swa.filesave.shared.validation.validator;

import de.hsos.swa.filesave.gateway.database.UserJPAEntity;
import de.hsos.swa.filesave.security.boundary.dto.UserDTO;
import de.hsos.swa.filesave.security.entity.UserEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidUserConstraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UserValidator implements ConstraintValidator<ValidUserConstraint, Object>{
    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context){

        if(obj == null){
            return false;
        }

        return switch(obj){
            case UserDTO dto ->
                validate(dto.username(), context);
            case UserEntity entity ->
                validate(entity.getUsername(), context);
            case UserJPAEntity jpaEntity ->
                validate(jpaEntity.getUsername(), context);
            default -> false;
        };
    }

    private boolean validate(String username, ConstraintValidatorContext context){
        //TODO: implement user validation
        return true;
    }
}

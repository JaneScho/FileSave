package de.hsos.swa.filesave.shared.validation.validator;

import de.hsos.swa.filesave.gateway.database.UserJPAEntity;
import de.hsos.swa.filesave.security.boundary.dto.UserDTO;
import de.hsos.swa.filesave.security.entity.UserEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidUserConstraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * @author Chantal Westenberg
 */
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
        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if(!isValidName(username)){
            context.buildConstraintViolationWithTemplate("Name is invalid");
            valid = false;
        }

        return valid;
    }

    private boolean isValidName(String username){
        if(username == null || username.isBlank()) return false;
        if(!username.equals(username.stripLeading())) return false;

        return username.matches("[a-zA-ZäöüÄÖÜß][a-zA-ZäöüÄÖÜß\\s\\-']{2,}");
    }
}

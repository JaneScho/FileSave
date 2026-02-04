package de.hsos.swa.filesave.shared.validation.validator;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.TagInputDTO;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.gateway.TagJPAEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TagInputValidator implements ConstraintValidator<ValidTagInputConstraint, Object>{

    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context){

        if(obj == null){
            return false;
        }

        System.out.println("VALIDATING TYPE: " + obj.getClass().getName());

        return switch(obj){
            case TagInputDTO(var tagContent) ->
                validate(tagContent, context);
            case TagDTO dto -> 
                validate(dto.tag(), context);
            case TagEntity entity ->
                validate(entity.getTagInhalt(), context);
            case TagJPAEntity jpaEntity ->
                validate(jpaEntity.getTagInhalt(), context);
            default -> handleUnknown(obj, context);
        };
    }

    private boolean handleUnknown(Object obj, ConstraintValidatorContext context) {
    // This is a safety net for proxies
    try {
        var method = obj.getClass().getMethod("tag");
        return validate((String) method.invoke(obj), context);
    } catch (Exception e) {
        System.out.println("VALIDATION FAILED: No 'tag' method found on " + obj.getClass().getName());
        return false;
    }
}

    private boolean validate(String tagContent, ConstraintValidatorContext context){
        context.disableDefaultConstraintViolation();

        if(!isValidTagContent(tagContent)){
            context.buildConstraintViolationWithTemplate("Invalid tagContent").addConstraintViolation();
            return false;
        }

        return true;
    }

    private boolean isValidTagContent(String tagContent){
        if(tagContent == null){
            return false;
        }

        if(!tagContent.equals(tagContent.stripLeading())){
            return false;
        }

        return tagContent.matches("^[a-zA-Z0-9äöüÄÖÜß-]+(?:\\s[a-zA-Z0-9äöüÄÖÜß-]+)*$");
    }
}

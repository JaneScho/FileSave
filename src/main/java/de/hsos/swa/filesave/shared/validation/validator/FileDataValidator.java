package de.hsos.swa.filesave.shared.validation.validator;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.EditFileDataResponseDTO;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.gateway.database.FileDataJPAEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * @author Chantal Westenberg
 */
public class FileDataValidator implements ConstraintValidator<ValidFileDataConstraint, Object>{

     @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context){
        if(obj == null){
            return false;
        }

        return switch(obj){
            case EditFileDataResponseDTO dto ->
                validate(dto.filename(), dto.filepath(), context);
            case FileDataEntity entity ->
                validate(entity.getFilename(), entity.getFilepath(), context);
            case FileDataJPAEntity jpaEntity ->
                validate(jpaEntity.getFilename(), jpaEntity.getFilepath(), context);
            default -> false;
        };
    }

    private boolean validate(String filename,
    String filepath,
    ConstraintValidatorContext context){
        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if(!isValidFilename(filename)){
            context.buildConstraintViolationWithTemplate("Invalid filename").addConstraintViolation();
            valid = false;
        }

        if(!isValidPath(filepath)){
            context.buildConstraintViolationWithTemplate("Invalid filepath").addConstraintViolation();
            valid = false;
        }

        return valid;
    }

    private boolean isValidPath(String filepath){
        if(!isValidText(filepath)){
            return false;
        }

        return filepath.matches("^(?![.\\/])(?!.*[ .]$)(?:[a-zA-Z0-9_\\-]+[ \\/])*?[a-zA-Z0-9_\\-]+[\\\\/]?$");
    }

    private boolean isValidFilename(String filename){
        if(!isValidText(filename)){
            return false;
        }

        return filename.matches("^(?![ .])(?!.*[ .]$)(?![a-zA-Z0-9.\\- ]*?(?:CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(?:\\.[a-zA-Z0-9]+)?$)[^<>:\"/\\\\|?*\\x00-\\x1F]+\\.[a-zA-Z0-9]{2,6}$");
    }

    private boolean isValidText(String text){
        if(text == null){
            return false;
        }

        if(!text.equals(text.stripLeading())){
            return false;
        }

        return true;
    }

}

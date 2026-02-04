package de.hsos.swa.filesave.shared.validation.validator;

import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataReducedForDeleteDTO;
import de.hsos.swa.filesave.bearbeiten.boundary.dto.FileDataReducedForEditDTO;
import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.gateway.FileDataJPAEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidFileDataConstraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FileDataValidator implements ConstraintValidator<ValidFileDataConstraint, Object>{

     @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context){
        if(obj == null){
            return false;
        }

        return switch(obj){
            case FileDataReducedForDeleteDTO deleteDTO ->
                validate(deleteDTO.filename(), deleteDTO.filepath(), context);
            case FileDataReducedForEditDTO(var filename, var filepath, var tags, var links) ->
                validate(filename, filepath, context);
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
        //Filetype!!!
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

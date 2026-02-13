package de.hsos.swa.filesave.upload.gateway.dbAcl;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;
import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;

/**
 * @author Jannes Schophuis
 */
public interface UploadTagRepo {
    TagEntity getTagById(String tagContent);
    TagEntity createTagInUpload( @ValidTagInputConstraint String tagInhalt);
}  

package de.hsos.swa.filesave.upload.gateway.dbAcl;

import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;

public interface UploadTagRepo {
    TagEntity getTagById(String tagContent);
    TagEntity createTag(String tagInhalt);
}  

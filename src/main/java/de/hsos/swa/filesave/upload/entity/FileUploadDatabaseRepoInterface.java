package de.hsos.swa.filesave.upload.entity;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import jakarta.validation.Valid;

public interface FileUploadDatabaseRepoInterface {
    FileDataEntity addFile(@Valid FileDataEntity fileDataEntity, String ownerName);
}

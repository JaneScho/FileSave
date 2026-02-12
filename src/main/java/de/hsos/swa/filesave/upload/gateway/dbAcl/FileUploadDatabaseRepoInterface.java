package de.hsos.swa.filesave.upload.gateway.dbAcl;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import jakarta.validation.Valid;

/**
 * @author Jannes Schophuis
 */
public interface FileUploadDatabaseRepoInterface {
    FileDataEntity addFile(@Valid FileDataEntity fileDataEntity, String ownerName);
    boolean deleteFile(String filename, String filepath);
}

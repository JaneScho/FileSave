package de.hsos.swa.filesave.download.entity;

import java.io.File;
import java.util.List;

import de.hsos.swa.filesave.shared.validation.constraints.ValidTagInputConstraint;

/**
 * @author Jannes Schophuis
 */
public interface FileStorageDownload {
    List<FileListEntity> listFolderFiles(String path);
    List<FileListEntity> listFolderFiles(String path, String relativeTo);
    File getFile(String path, String fileName);
    void createRootDir(String username);
    List<FileListEntity> listFilesByTag(@ValidTagInputConstraint String tagName, String username);
}

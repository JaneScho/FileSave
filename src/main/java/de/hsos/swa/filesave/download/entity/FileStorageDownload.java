package de.hsos.swa.filesave.download.entity;

import java.io.File;
import java.util.List;

public interface FileStorageDownload {
    List<FileListEntity> listFolderFiles(String path);
    List<FileListEntity> listFolderFiles(String path, String relativeTo);
    File getFile(String path, String fileName);
    void createRootDir(String username);
    List<FileListEntity> listFilesByTag(String tagName, String username);
}

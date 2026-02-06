package de.hsos.swa.filesave.download.entity;

import java.io.File;
import java.util.List;

public interface FileStorageDownload {
    List<FileListEntity> listFolderFiles(String path);
    File getFile(String path, String fileName);
}

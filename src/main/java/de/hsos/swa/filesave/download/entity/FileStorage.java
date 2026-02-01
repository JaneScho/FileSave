package de.hsos.swa.filesave.download.entity;

import java.util.List;

public interface FileStorage {
    List<FileListEntity> listFolderFiles(String path);
    
}

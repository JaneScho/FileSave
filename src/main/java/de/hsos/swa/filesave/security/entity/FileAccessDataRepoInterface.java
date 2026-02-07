package de.hsos.swa.filesave.security.entity;

import java.util.Optional;

public interface FileAccessDataRepoInterface {

    Optional<FileAccessDataEntity> getFileAccessData(String filename, String filepath);

}

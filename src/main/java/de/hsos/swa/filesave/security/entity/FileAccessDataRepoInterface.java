package de.hsos.swa.filesave.security.entity;

import java.util.Optional;

/**
 * @author Chantal Westenberg
 */
public interface FileAccessDataRepoInterface {

    Optional<FileAccessDataEntity> getFileAccessData(String filename, String filepath);

}

package de.hsos.swa.filesave.security.entity;

import java.util.Optional;

/**
 * This interface defines the methods used to check the authorisation of a user when it comes to changing or accessing file data.
 * 
 * @author Chantal Westenberg
 */
public interface FileAccessDataRepoInterface {

    Optional<FileAccessDataEntity> getFileAccessData(String filename, String filepath);

}

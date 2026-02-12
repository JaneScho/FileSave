package de.hsos.swa.filesave.bearbeiten.entity;

import java.util.List;

import jakarta.validation.Valid;

/**
 * @author Chantal Westenberg
 */
public interface EditFileDataInterface {
    public FileDataEntity editTags(String filename, String filepath, List<@Valid TagEntity> tags);
    public boolean deleteFile(String filename, String filepath);
}

package de.hsos.swa.filesave.bearbeiten.entity;

import java.util.List;

import jakarta.validation.Valid;

/**
 * This interface defines the base of the methods used to edit the tags of a file or to delete a file.
 * @author Chantal Westenberg
 */
public interface EditFileDataInterface {
    public FileDataEntity editTags(String filename, String filepath, List<@Valid TagEntity> tags);
    public boolean deleteFile(String filename, String filepath);
}

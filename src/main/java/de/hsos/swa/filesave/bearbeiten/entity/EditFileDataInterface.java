package de.hsos.swa.filesave.bearbeiten.entity;

import java.util.List;

import jakarta.validation.Valid;

public interface EditFileDataInterface {
    public FileDataEntity editTags(String filename, String filepath, @Valid List<TagEntity> tags);
    public boolean deleteFile(String filename, String filepath);
}

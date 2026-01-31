package de.hsos.swa.filesave.bearbeiten.entity;

import java.util.List;

public interface EditFileDataInterface {
    public FileDataEntity editTags(String filename, String filepath, List<TagEntity> tags);
    public boolean deleteFile(String filename, String filepath);
}

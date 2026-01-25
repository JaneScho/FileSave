package de.hsos.swa.filesave.bearbeiten.entity;

public interface EditFileDataInterface {
    public FileDataEntity removeTag(Long fileId, Long tagId);
    public FileDataEntity addTag(Long fileId, Long tagId);
}

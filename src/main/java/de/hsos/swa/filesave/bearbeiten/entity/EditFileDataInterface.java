package de.hsos.swa.filesave.bearbeiten.entity;

public interface EditFileDataInterface {
    //TODO: maybe change the parameters
    public FileDataEntity removeTag(Long fileId, Long tagId);
    public FileDataEntity addTag(Long fileId, Long tagId);
}

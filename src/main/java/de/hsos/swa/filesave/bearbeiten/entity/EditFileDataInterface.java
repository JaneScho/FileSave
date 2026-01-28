package de.hsos.swa.filesave.bearbeiten.entity;

public interface EditFileDataInterface {
    //TODO: maybe change the parameters -> dependes on identifiyer for file
    public FileDataEntity removeTag(Long fileId, Long tagId);
    public FileDataEntity addTag(Long fileId, Long tagId);
}

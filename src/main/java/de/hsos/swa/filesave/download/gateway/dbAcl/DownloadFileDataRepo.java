package de.hsos.swa.filesave.download.gateway.dbAcl;

import java.util.List;

import de.hsos.swa.filesave.bearbeiten.entity.FileDataEntity;
import de.hsos.swa.filesave.bearbeiten.entity.TagEntity;

public interface DownloadFileDataRepo {
    List<FileDataEntity> searchByTag(TagEntity tag, String username);
    FileDataEntity getFileById(String filename, String filepath);
}
